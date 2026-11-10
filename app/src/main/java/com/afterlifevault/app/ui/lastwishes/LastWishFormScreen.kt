package com.afterlifevault.app.ui.lastwishes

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
fun LastWishFormScreen(
    lastWish: LastWishItem? = null,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},

    onSaveClick: (
        lastWishId: String?,
        title: String,
        recipient: String,
        content: String
    ) -> Unit = { _, _, _, _ -> }
) {

    val isEditMode =
        lastWish != null


    var title by remember(lastWish?.id) {
        mutableStateOf(
            lastWish?.title ?: ""
        )
    }


    var recipient by remember(lastWish?.id) {
        mutableStateOf(
            lastWish?.recipient ?: ""
        )
    }


    var content by remember(lastWish?.id) {
        mutableStateOf(
            lastWish?.content ?: ""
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

            // =================================================
            // ÜST BAR
            // =================================================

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
                                "Son İsteği Düzenle"
                            } else {
                                "Yeni Son İstek"
                            },
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )


                    Text(
                        text =
                            if (isEditMode) {
                                "Kayıtlı isteğinizin bilgilerini güncelleyin."
                            } else {
                                "Kasanıza yeni bir kişisel istek veya talimat ekleyin."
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


            // =================================================
            // FORM
            // =================================================

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color =
                    VaultSurface.copy(alpha = 0.94f)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Başlık",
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
                                text = "Örn. Aileme Son İsteklerim"
                            )
                        },

                        singleLine = true,

                        shape =
                            RoundedCornerShape(13.dp),

                        colors =
                            lastWishTextFieldColors()
                    )


                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )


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
                                text = "İsteğin açılacağı kişi"
                            )
                        },

                        singleLine = true,

                        shape =
                            RoundedCornerShape(13.dp),

                        colors =
                            lastWishTextFieldColors()
                    )


                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )


                    Text(
                        text = "Son İstek / Talimat",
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
                                    "İstek ve talimatlarınızı buraya yazın..."
                            )
                        },

                        shape =
                            RoundedCornerShape(13.dp),

                        colors =
                            lastWishTextFieldColors()
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =================================================
            // BİLGİ
            // =================================================

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color =
                    Color(0xFF8661C5).copy(alpha = 0.12f)
            ) {

                Text(
                    text =
                        "Bu kayıt dijital emanet niteliğindedir. " +
                                "Belirlenen erişim koşulları tamamlandığında " +
                                "yetkilendirilmiş alıcıya açılması planlanmaktadır.",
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


            // =================================================
            // KAYDET
            // =================================================

            Button(
                onClick = {

                    if (isFormValid) {

                        onSaveClick(
                            lastWish?.id,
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
                            "Son İsteği Kaydet"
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
private fun lastWishTextFieldColors() =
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
// PREVIEW
// =============================================================

@Preview(
    name = "Yeni Son İstek",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun NewLastWishScreenPreview() {

    AfterLifeVaultTheme {

        LastWishFormScreen(
            lastWish = null
        )
    }
}