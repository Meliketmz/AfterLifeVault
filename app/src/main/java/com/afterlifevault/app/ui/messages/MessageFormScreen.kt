package com.afterlifevault.app.ui.messages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun MessageFormScreen(
    message: MessageItem? = null,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},

    onSaveClick: (
        messageId: String?,
        title: String,
        recipient: String,
        content: String
    ) -> Unit = { _, _, _, _ -> }
) {

    val isEditMode =
        message != null


    // =========================================================
    // FORM DEĞERLERİ
    // =========================================================

    var title by remember(message?.id) {
        mutableStateOf(
            message?.title ?: ""
        )
    }


    var recipient by remember(message?.id) {
        mutableStateOf(
            message?.recipient ?: ""
        )
    }


    var content by remember(message?.id) {
        mutableStateOf(
            message?.content ?: ""
        )
    }


    val isFormValid =
        title.isNotBlank() &&
                recipient.isNotBlank() &&
                content.isNotBlank()


    AppBackground(
        modifier = modifier
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 18.dp
                )
        ) {

            // =====================================================
            // ÜST BAR
            // =====================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color =
                        VaultSurface.copy(alpha = 0.92f)
                ) {

                    IconButton(
                        onClick = onBackClick
                    ) {

                        Text(
                            text = "‹",
                            fontSize = 31.sp,
                            color = Color.White
                        )
                    }
                }


                Spacer(
                    modifier = Modifier.width(12.dp)
                )


                Column {

                    Text(
                        text =
                            if (isEditMode) {
                                "Mesajı Düzenle"
                            } else {
                                "Yeni Mesaj"
                            },
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )


                    Text(
                        text =
                            if (isEditMode) {
                                "Kayıtlı mesajınızın bilgilerini güncelleyin."
                            } else {
                                "Kasanıza yeni bir özel mesaj ekleyin."
                            },
                        fontSize = 12.sp,
                        color =
                            Color.White.copy(alpha = 0.62f)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(22.dp)
            )


            // =====================================================
            // FORM
            // =====================================================

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color =
                    VaultSurface.copy(alpha = 0.94f)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    // -------------------------------------------------
                    // BAŞLIK
                    // -------------------------------------------------

                    Text(
                        text = "Mesaj Başlığı",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color =
                            Color.White.copy(alpha = 0.72f)
                    )


                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )


                    OutlinedTextField(
                        value = title,

                        onValueChange = {
                            title = it
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        placeholder = {
                            Text(
                                text = "Örn. Anneme Mektup"
                            )
                        },

                        singleLine = true,

                        shape =
                            RoundedCornerShape(13.dp),

                        colors =
                            messageTextFieldColors()
                    )


                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )


                    // -------------------------------------------------
                    // ALICI
                    // -------------------------------------------------

                    Text(
                        text = "Alıcı",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color =
                            Color.White.copy(alpha = 0.72f)
                    )


                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )


                    OutlinedTextField(
                        value = recipient,

                        onValueChange = {
                            recipient = it
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        placeholder = {
                            Text(
                                text =
                                    "Mesajın açılacağı kişi"
                            )
                        },

                        singleLine = true,

                        shape =
                            RoundedCornerShape(13.dp),

                        colors =
                            messageTextFieldColors()
                    )


                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )


                    // -------------------------------------------------
                    // MESAJ
                    // -------------------------------------------------

                    Text(
                        text = "Mesaj",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color =
                            Color.White.copy(alpha = 0.72f)
                    )


                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )


                    OutlinedTextField(
                        value = content,

                        onValueChange = {
                            content = it
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp),

                        placeholder = {
                            Text(
                                text =
                                    "Mesajınızı buraya yazın..."
                            )
                        },

                        shape =
                            RoundedCornerShape(13.dp),

                        colors =
                            messageTextFieldColors()
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =====================================================
            // BİLGİ
            // =====================================================

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color =
                    VaultPrimary.copy(alpha = 0.10f)
            ) {

                Text(
                    text =
                        "Bu mesaj yalnızca belirlediğiniz erişim koşulları " +
                                "tamamlandığında yetkilendirilmiş alıcıya açılacaktır.",
                    modifier = Modifier.padding(13.dp),
                    fontSize = 11.sp,
                    lineHeight = 17.sp,
                    color =
                        Color.White.copy(alpha = 0.68f)
                )
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =====================================================
            // KAYDET
            // =====================================================

            Button(
                onClick = {

                    if (isFormValid) {

                        onSaveClick(
                            message?.id,
                            title.trim(),
                            recipient.trim(),
                            content.trim()
                        )
                    }
                },

                enabled = isFormValid,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),

                shape =
                    RoundedCornerShape(14.dp),

                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            VaultPrimary,

                        contentColor =
                            VaultDarkBg,

                        disabledContainerColor =
                            VaultPrimary.copy(
                                alpha = 0.30f
                            ),

                        disabledContentColor =
                            Color.White.copy(
                                alpha = 0.45f
                            )
                    )
            ) {

                Text(
                    text =
                        if (isEditMode) {
                            "Değişiklikleri Kaydet"
                        } else {
                            "Mesajı Kaydet"
                        },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}


// =============================================================
// TEXT FIELD RENKLERİ
// =============================================================

@Composable
private fun messageTextFieldColors() =
    OutlinedTextFieldDefaults.colors(

        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,

        focusedBorderColor = VaultPrimary,

        unfocusedBorderColor =
            Color.White.copy(alpha = 0.18f),

        cursorColor = VaultPrimary,

        focusedPlaceholderColor =
            Color.White.copy(alpha = 0.35f),

        unfocusedPlaceholderColor =
            Color.White.copy(alpha = 0.35f),

        focusedContainerColor =
            Color(0xFF0E2033)
                .copy(alpha = 0.55f),

        unfocusedContainerColor =
            Color(0xFF0E2033)
                .copy(alpha = 0.55f)
    )


// =============================================================
// YENİ MESAJ PREVIEW
// =============================================================

@Preview(
    name = "Yeni Mesaj",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun NewMessageScreenPreview() {

    AfterLifeVaultTheme {

        MessageFormScreen(
            message = null
        )
    }
}


// =============================================================
// DÜZENLE PREVIEW
// =============================================================

@Preview(
    name = "Mesaj Düzenle",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun EditMessageScreenPreview() {

    AfterLifeVaultTheme {

        MessageFormScreen(
            message = MessageItem(
                id = "message_1",
                title = "Anneme Mektup",
                recipient = "Ayşe Şen",
                date = "12.09.2026",
                category = "Özel Mesaj",
                content =
                    "Canım annem,\n\n" +
                            "Seni çok seviyorum."
            )
        )
    }
}