package com.qupid.stiletto.config

/**
 * Deployment configuration for the Stiletto (STLT) token.
 *
 * Every address in here is a real, verified on-chain deployment. Networks where Stiletto is not
 * deployed yet have `stilettoToken = null`, and the UI shows "not deployed" instead of inventing data.
 *
 * History: the previous version of this file listed Arbitrum One / Ethereum / Sepolia addresses that
 * were not Stiletto contracts at all (several were well-known third-party mainnet contracts, e.g. the
 * Uniswap V2 router, USDC, LINK and DAI). They were removed so nobody can send funds to them by mistake.
 */
object DeploymentConfig {

    data class NetworkConfig(
        val name: String,
        val chainId: Long,
        /** Public JSON-RPC endpoint (read-only calls only; the app never signs transactions). */
        val rpcUrl: String,
        /** Block explorer used for tx / address links. */
        val explorerUrl: String,
        /** Blockscout API v2 base URL, used for event history (no API key required). */
        val blockscoutApiUrl: String,
        /** Safe{Wallet} network prefix, e.g. "basesep" -> app.safe.global/home?safe=basesep:0x... */
        val safeNetworkPrefix: String,
        /** Stiletto ERC-20 contract, or null if not deployed on this network. */
        val stilettoToken: String?,
        /** Safe multi-sig that owns the Stiletto contract (the only account allowed to run admin functions). */
        val ownerSafe: String?,
        /** Token treasury (receives the 10% pre-mine). */
        val treasury: String?,
        /** Dev fund (receives the 2% dev share of mining rewards). */
        val devFund: String?,
        /** Block the token was deployed in. */
        val deployBlock: Long?
    ) {
        val isDeployed: Boolean get() = stilettoToken != null
    }

    /**
     * Base Sepolia testnet deployment v2 (Ownable2Step build), done 2026-12-07 with Hardhat Ignition
     * (tx 0x8195d1d8312fc4b61343fcd5fa8497188d5c7284a81c90ad65e18e9524ebd0e4).
     * The Safe accepted ownership on 2026-12-07 (tx 0x878cfbdcca51aca514495b25959cda5f5832b65efed61d4d638a774edd98f7c9).
     * The v1 token 0x0602074976325a455BA3Fc53fD43294C5a3ABd66 (2026-09-26, one-step Ownable) is retired.
     */
    val BASE_SEPOLIA = NetworkConfig(
        name = "Base Sepolia",
        chainId = 84532L,
        rpcUrl = "https://sepolia.base.org",
        explorerUrl = "https://sepolia.basescan.org",
        blockscoutApiUrl = "https://base-sepolia.blockscout.com/api/v2",
        safeNetworkPrefix = "basesep",
        stilettoToken = "0xc74708521D7c6155c0a79c7786D9faB47283341d",
        ownerSafe = "0xd8cb95124fbc5611Ad834ac3efDff85048FA0724",
        treasury = "0x375CEf117533803cB287ad80Ddca179117e63BEE",
        devFund = "0x391F652bc3c948dBf7Bde95591eB9Dac13B18ea1",
        deployBlock = 68675740L
    )

    /**
     * Base mainnet. Not deployed yet: mainnet requires the external audit and the 3-of-5 Safe
     * (see GO-LIVE-RUNBOOK phases 3–5). Fill these in only from the real mainnet deployment.
     */
    val BASE_MAINNET = NetworkConfig(
        name = "Base",
        chainId = 8453L,
        rpcUrl = "https://mainnet.base.org",
        explorerUrl = "https://basescan.org",
        blockscoutApiUrl = "https://base.blockscout.com/api/v2",
        safeNetworkPrefix = "base",
        stilettoToken = null,
        ownerSafe = null,
        treasury = null,
        devFund = null,
        deployBlock = null
    )

    val ALL_NETWORKS = listOf(BASE_SEPOLIA, BASE_MAINNET)

    /** Active network. Base Sepolia until mainnet is live. */
    var currentNetwork: NetworkConfig = BASE_SEPOLIA

    const val SAFE_APP_URL = "https://app.safe.global"

    fun safeHomeUrl(net: NetworkConfig = currentNetwork): String? =
        net.ownerSafe?.let { "$SAFE_APP_URL/home?safe=${net.safeNetworkPrefix}:$it" }

    fun safeQueueUrl(net: NetworkConfig = currentNetwork): String? =
        net.ownerSafe?.let { "$SAFE_APP_URL/transactions/queue?safe=${net.safeNetworkPrefix}:$it" }

    fun safeTxBuilderUrl(net: NetworkConfig = currentNetwork): String? =
        net.ownerSafe?.let {
            "$SAFE_APP_URL/apps/open?safe=${net.safeNetworkPrefix}:$it&appUrl=https%3A%2F%2Fapps-portal.safe.global%2Ftx-builder"
        }

    fun explorerTxUrl(txHash: String, net: NetworkConfig = currentNetwork) = "${net.explorerUrl}/tx/$txHash"
    fun explorerAddressUrl(address: String, net: NetworkConfig = currentNetwork) = "${net.explorerUrl}/address/$address"
    fun explorerTokenUrl(net: NetworkConfig = currentNetwork) = net.stilettoToken?.let { "${net.explorerUrl}/token/$it" }
}
