package com.example.data.service

import com.example.data.model.CardStyle
import com.example.data.model.Skin

/**
 * Result data class for Google Wallet Pass operations.
 */
data class PassExportResult(
    val success: Boolean,
    val message: String,
    val passUri: String? = null
)

/**
 * Abstraction layer for future integration with the Google Wallet API.
 *
 * NOTE: WalletSkins creates visual digital card and pass skins.
 * This service is prepared to handle Google Wallet Generic Pass or Loyalty Pass
 * objects in future phases via the Google Wallet REST API / Google Pay API for Passes.
 * It strictly avoids promising to alter real bank-issued payment credentials.
 */
interface WalletPassService {
    /**
     * Checks if Google Wallet client is available on this device.
     */
    fun isGoogleWalletAvailable(): Boolean

    /**
     * Generates a preview payload or wallet-ready pass object definition.
     */
    suspend fun generateWalletPassDraft(
        skin: Skin,
        cardholderName: String,
        passSubtitle: String
    ): PassExportResult

    /**
     * Prepares pass token and initiates Google Wallet save intent.
     * Ready to be hooked into Google Pay / Google Wallet SDK.
     */
    suspend fun requestAddToWallet(
        passId: String,
        title: String,
        style: CardStyle
    ): PassExportResult
}

/**
 * Standard implementation providing local mock responses and architecture readiness.
 */
class MockWalletPassServiceImpl : WalletPassService {
    override fun isGoogleWalletAvailable(): Boolean = true

    override suspend fun generateWalletPassDraft(
        skin: Skin,
        cardholderName: String,
        passSubtitle: String
    ): PassExportResult {
        return PassExportResult(
            success = true,
            message = "Wallet-ready pass layout generated for \"${skin.name}\"",
            passUri = "https://walletskins.app/passes/preview/${skin.id}"
        )
    }

    override suspend fun requestAddToWallet(
        passId: String,
        title: String,
        style: CardStyle
    ): PassExportResult {
        return PassExportResult(
            success = true,
            message = "Pass preview ready. Google Wallet integration will be enabled in upcoming release.",
            passUri = "googlewallet://save/pass/$passId"
        )
    }
}
