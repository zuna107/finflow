package com.finflow.ui.navigation

import android.app.Activity
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import com.finflow.R
import com.finflow.ui.screens.auth.AuthViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@Composable
fun rememberGoogleSignInLauncher(
    context: Context,
    authViewModel: AuthViewModel,
    onSuccessNavigate: () -> Unit
): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                if (account != null) {
                    val token = account.idToken
                    if (token.isNullOrBlank()) {
                        authViewModel.onGoogleSignInFailure(
                            "Token Google tidak tersedia. Pastikan SHA-1 debug & Google Sign-In aktif di Firebase Console."
                        )
                    } else {
                        authViewModel.onGoogleSignInSuccess(
                            displayName = account.displayName ?: "Google User",
                            email = account.email ?: "",
                            photoUrl = account.photoUrl?.toString(),
                            idToken = token,
                            onSuccess = onSuccessNavigate
                        )
                    }
                }
            } catch (e: ApiException) {
                authViewModel.onGoogleSignInFailure(
                    "Gagal login dengan Google (kode ${e.statusCode}): ${e.localizedMessage ?: "Terjadi kesalahan"}"
                )
            } catch (e: Exception) {
                authViewModel.onGoogleSignInFailure(
                    "Gagal login dengan Google: ${e.localizedMessage ?: "Terjadi kesalahan"}"
                )
            }
        }
    }

    return {
        val webClientId = runCatching {
            context.getString(R.string.default_web_client_id)
        }.getOrNull() ?: "823621361135-tt8s58erh0svasi7ar9oc5eb6r6hshve.apps.googleusercontent.com"

        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .requestProfile()
            .build()

        val googleSignInClient = GoogleSignIn.getClient(context, gso)
        googleSignInClient.signOut().addOnCompleteListener {
            launcher.launch(googleSignInClient.signInIntent)
        }
    }
}

