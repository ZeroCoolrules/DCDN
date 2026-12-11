# Changelog

## 2026-12-11 — Rename the app to Stiletto

**Why:** owner request: the project is now called Stiletto (token name Stiletto, symbol STLT). Rename only; no logic,
screen or network changes.

- App name `Stiletto` (launcher label via `app_name`, top app bar, logo description, Gradle project name, metadata.json).
- Package: `applicationId` and `namespace` are now `com.qupid.stiletto` (was the AI Studio placeholder id /
  `com.example`). Sources moved to `com/qupid/stiletto/` in main, test and androidTest; every `package`/`import` updated.
  A phone with the old build sees this as a new app (different applicationId).
- Token: displayed unit is `STLT`; the token address field is `NetworkConfig.stilettoToken`, the lookup balance `stilettoBalance`.
- Same Base Sepolia config: token `0xc747…341d`, Safe `0xd8cb…0724`, treasury, dev fund, deploy block unchanged.
- The token name and symbol on screens like Supply & Allocation are read live from the contract (`name()`, `symbol()`),
  so they show whatever the deployed contract returns. `LiveChainTest` now checks the symbol is non-blank instead of a fixed value.
- Screenshot goldens re-recorded with the new name.

## 2026-12-07 — Point the app at Stiletto v2 (Ownable2Step)

**Why:** Stiletto was redeployed on Base Sepolia from the newer contract source (two-step ownership, DC-06,
and the DC-07 fix). The v1 token `0x0602074976325a455BA3Fc53fD43294C5a3ABd66` is retired.

### Changed
- `config/DeploymentConfig.kt`: Base Sepolia `stilettoToken` is now `0xc74708521D7c6155c0a79c7786D9faB47283341d`,
  `deployBlock` 68675740. Owner Safe, treasury and dev fund are unchanged. The owner Safe accepted
  ownership on 2026-12-07.
- `repository/ExplorerRepository.kt`: decodes `OwnershipTransferStarted` as "Ownership offered", so the
  two-step handoff no longer shows as an unknown event.
- Tests: config test checks the v2 address and deploy block; the live test also expects the
  "Ownership offered" event.


## 2026-09-30 — Base Sepolia, real on-chain data only

**Why:** the app shipped with demo data. It showed invented balances, proposals and payouts, and it had
Arbitrum and Ethereum addresses that are not Stiletto contracts. Several of those addresses belong to other
projects' real mainnet contracts (Uniswap V2 router, USDC, LINK, DAI). Any failed RPC call quietly fell
back to made-up numbers. This release makes every figure in the app come from the chain, or say
"unavailable".

### Changed
- `config/DeploymentConfig.kt`: only real deployments are listed. Base Sepolia has the Stiletto token, the
  owner Safe, the treasury and the dev fund. Base mainnet is present but set to "not deployed". The fake
  Arbitrum, Ethereum and Sepolia configs and the unused ABI string table are gone.
- `repository/WalletRepository.kt`: now read-only. The `privateKey` / `RawTransactionManager` signing
  path is removed, so the app never holds a key. There are no fallback values (such as 100M balances,
  a nonce of 14 or simulated hashes). Failures come back as `Result.failure`.
- `ui/screens/TokenAllocationScreen.kt`: the donut chart and table are built from live `totalSupply`,
  `MAX_SUPPLY`, `remainingSupply`, `pendingLockedRewards` and the balances. The slices add up exactly
  to MAX_SUPPLY.
- `ui/screens/GovernanceScreen.kt`: shows the live Safe (owners, threshold, nonce, version) and checks
  that `owner()` is the Safe. It links out to Safe{Wallet} (home, queue, Transaction Builder) for
  proposing and signing. The demo Timelock proposals are removed, because no Timelock is deployed.
- `ui/screens/TreasuryHistoryScreen.kt`: real contract events from the Blockscout API (no key needed),
  decoded locally from topic0. The public RPC limits `eth_getLogs` to 1,000 blocks, so it cannot be
  used for this.
- `MainActivity.kt`: a single `TreasuryViewModel` shared by all tabs. The header shows the live supply,
  and there is a refresh button.

### Added
- `repository/ExplorerRepository.kt`, `viewmodel/TreasuryViewModel.kt`, `ui/components/ChainUi.kt`
- `ui/screens/WalletLookupScreen.kt`: a read-only lookup for any address. It shows the Stiletto and ETH
  balance, whether the address is a minter, whether it is a Safe owner, and whether it is exempt from
  the max-wallet limit.
- Tests: config, decoding and allocation unit tests, four Roborazzi screenshots, and an opt-in
  `LiveChainTest` (`LIVE_CHAIN=1`).

### Removed (still available in git history)
- `ui/screens/WalletConnectScreen.kt` ("Hardware Key" tab). Its Scan button never registered an NFC
  reader. The only path that worked was `simulateNfcHandshake()`, which returned a hard-coded signer
  and signature. The biometric step auto-approved when no activity was available. Hardware signing
  belongs in Safe{Wallet}, which supports Ledger and Trezor. `security/NfcProtocolConstants.kt` and
  `BiometricAuthManager.kt` are kept.
- `viewmodel/GovernanceViewModel.kt`, `ui/components/RechartsTokenFlowView.kt` (a WebView chart of
  invented monthly reserves) and `data/model/TokenAllocation.kt`.
