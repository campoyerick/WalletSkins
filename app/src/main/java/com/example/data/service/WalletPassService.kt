package com.example.data.service

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

/** What a pass is built from; mirrors the `kind` accepted by the `createWalletPass` function. */
enum class PassSource(val wireName: String) {
    SKIN("skin"),
    CREATION("creation")
}

/**
 * Google Wallet Generic passes that carry a WalletSkins design. These are standalone digital passes;
 * they never alter bank-issued payment cards.
 */
interface WalletPassService {
    /** Returns the "Add to Google Wallet" URL for the given design. */
    suspend fun createSaveUrl(source: PassSource, id: String): String
}

class FirebaseWalletPassService(
    private val functions: FirebaseFunctions = FirebaseFunctions.getInstance("us-central1")
) : WalletPassService {
    override suspend fun createSaveUrl(source: PassSource, id: String): String {
        val result = functions.getHttpsCallable("createWalletPass")
            .call(mapOf("kind" to source.wireName, "id" to id))
            .await()
        return (result.getData() as? Map<*, *>)?.get("saveUrl") as? String
            ?: error("createWalletPass returned no saveUrl")
    }
}
