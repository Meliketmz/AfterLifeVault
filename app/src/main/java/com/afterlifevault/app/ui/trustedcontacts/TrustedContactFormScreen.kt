package com.afterlifevault.app.ui.trustedcontacts

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface
import com.afterlifevault.app.ui.vault.VaultItemUiModel
import com.afterlifevault.app.ui.vault.demoVaultItems


@Composable
fun TrustedContactFormScreen(
    existingContact: TrustedContactItem? = null,
    availableVaultItems: List<VaultItemUiModel> = demoVaultItems,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        fullName: String,
        email: String,
        relationship: String,
        note: String,
        assignedVaultItemIds: List<String>
    ) -> Unit = { _, _, _, _, _ -> }
) {

    // =========================================================
    // FORM MODU
    // =========================================================

    val isEditMode =
        existingContact != null


    // =========================================================
    // FORM ALANLARI
    // =========================================================

    var fullName by remember(existingContact?.id) {

        mutableStateOf(
            existingContact
                ?.fullName
                .orEmpty()
        )
    }


    var email by remember(existingContact?.id) {

        mutableStateOf(
            existingContact
                ?.email
                .orEmpty()
        )
    }


    var relationship by remember(existingContact?.id) {

        mutableStateOf(
            existingContact
                ?.relationship
                ?: TrustedContactRelationships.items.first()
        )
    }


    var note by remember(existingContact?.id) {

        mutableStateOf(
            existingContact
                ?.note
                .orEmpty()
        )
    }


    // =========================================================
    // SEÇİLEN EMANETLER
    //
    // Başlık yerine benzersiz emanet ID'leri tutuluyor.
    // =========================================================

    var selectedVaultItemIds by remember(existingContact?.id) {

        mutableStateOf(
            existingContact
                ?.assignedVaultItemIds
                ?.toSet()
                ?: emptySet()
        )
    }


    // =========================================================
    // AÇIK KATEGORİLER
    //
    // İlk açılışta bütün kategoriler kapalıdır.
    // =========================================================

    var expandedCategories by remember(existingContact?.id) {

        mutableStateOf(
            emptySet<String>()
        )
    }


    // =========================================================
    // İLİŞKİ MENÜSÜ
    // =========================================================

    var relationshipMenuExpanded by remember {

        mutableStateOf(
            false
        )
    }


    // =========================================================
    // FORM DOĞRULAMA
    // =========================================================

    var hasAttemptedSubmit by remember {

        mutableStateOf(
            false
        )
    }


    val trimmedFullName =
        fullName.trim()


    val trimmedEmail =
        email.trim()


    val isFullNameValid =
        trimmedFullName.isNotEmpty()


    val isEmailValid =

        trimmedEmail.matches(
            Regex(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
            )
        )


    val isRelationshipValid =
        relationship.isNotBlank()


    val isFormValid =
        isFullNameValid &&
                isEmailValid &&
                isRelationshipValid


    // =========================================================
    // EMANETLERİ KATEGORİLERE AYIR
    // =========================================================

    val groupedVaultItems =

        availableVaultItems.groupBy { vaultItem ->

            trustedContactVaultCategory(
                vaultItem
            )
        }


    // Kategorilerin ekranda her zaman aynı sırada
    // görünmesini sağlıyoruz.

    val preferredCategoryOrder =
        listOf(
            "Son İstekler",
            "Mesajlar",
            "Fotoğraf / Video",
            "Belgeler",
            "Finansal Bilgiler",
            "Dijital Hesaplar",
            "Abonelikler",
            "Sigorta",
            "Diğer"
        )


    val orderedCategories =

        preferredCategoryOrder
            .filter { category ->

                groupedVaultItems[
                    category
                ]
                    .orEmpty()
                    .isNotEmpty()
            } +
                groupedVaultItems.keys
                    .filterNot { category ->

                        category in
                                preferredCategoryOrder
                    }


    // =========================================================
    // EKRAN
    // =========================================================

    AppBackground {

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal = 16.dp,
                        vertical = 14.dp
                    )
        ) {

            // =================================================
            // BAŞLIK
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Surface(
                    modifier =
                        Modifier.clickable {

                            onBackClick()
                        },
                    shape =
                        RoundedCornerShape(
                            12.dp
                        ),
                    color =
                        VaultSurface.copy(
                            alpha = 0.95f
                        )
                ) {

                    Text(
                        text = "‹",
                        modifier =
                            Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 7.dp
                            ),
                        fontSize = 30.sp,
                        color = Color.White
                    )
                }


                Spacer(
                    modifier =
                        Modifier.width(
                            12.dp
                        )
                )


                Column {

                    Text(
                        text =
                            if (isEditMode) {
                                "Vekili Düzenle"
                            } else {
                                "Yeni Vekil"
                            },
                        fontSize = 24.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color = Color.White
                    )


                    Text(
                        text =
                            if (isEditMode) {
                                "Vekil bilgilerini ve emanet erişimlerini düzenleyin."
                            } else {
                                "Güvendiğiniz kişiyi vekil olarak ekleyin."
                            },
                        fontSize = 12.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.62f
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )


            // =================================================
            // AD SOYAD
            // =================================================

            FormLabel(
                text = "Ad Soyad"
            )


            OutlinedTextField(
                value =
                    fullName,
                onValueChange = {

                    if (
                        it.length <= 100
                    ) {

                        fullName =
                            it
                    }
                },
                modifier =
                    Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {

                    Text(
                        text =
                            "Örn. Resul Yılmaz"
                    )
                },
                isError =
                    hasAttemptedSubmit &&
                            !isFullNameValid,
                supportingText = {

                    if (
                        hasAttemptedSubmit &&
                        !isFullNameValid
                    ) {

                        Text(
                            text =
                                "Ad soyad alanı boş bırakılamaz."
                        )
                    }
                },
                colors =
                    trustedContactTextFieldColors()
            )


            Spacer(
                modifier =
                    Modifier.height(
                        14.dp
                    )
            )


            // =================================================
            // E-POSTA
            // =================================================

            FormLabel(
                text = "E-posta"
            )


            OutlinedTextField(
                value =
                    email,
                onValueChange = {

                    if (
                        it.length <= 150
                    ) {

                        email =
                            it
                    }
                },
                modifier =
                    Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {

                    Text(
                        text =
                            "ornek@email.com"
                    )
                },
                isError =
                    hasAttemptedSubmit &&
                            !isEmailValid,
                supportingText = {

                    if (
                        hasAttemptedSubmit &&
                        !isEmailValid
                    ) {

                        Text(
                            text =
                                "Geçerli bir e-posta adresi girin."
                        )
                    }
                },
                colors =
                    trustedContactTextFieldColors()
            )


            Spacer(
                modifier =
                    Modifier.height(
                        14.dp
                    )
            )


            // =================================================
            // YAKINLIK
            // =================================================

            FormLabel(
                text = "Yakınlık"
            )


            Box(
                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Surface(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable {

                                relationshipMenuExpanded =
                                    true
                            },
                    shape =
                        RoundedCornerShape(
                            12.dp
                        ),
                    color =
                        VaultSurface.copy(
                            alpha = 0.92f
                        )
                ) {

                    Row(
                        modifier =
                            Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 15.dp
                            ),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text =
                                relationship,
                            color =
                                Color.White,
                            fontSize =
                                14.sp
                        )


                        Text(
                            text = "⌄",
                            color =
                                VaultPrimary,
                            fontSize =
                                18.sp
                        )
                    }
                }


                DropdownMenu(
                    expanded =
                        relationshipMenuExpanded,
                    onDismissRequest = {

                        relationshipMenuExpanded =
                            false
                    }
                ) {

                    TrustedContactRelationships
                        .items
                        .forEach { item ->

                            DropdownMenuItem(
                                text = {

                                    Text(
                                        text =
                                            item
                                    )
                                },
                                onClick = {

                                    relationship =
                                        item


                                    relationshipMenuExpanded =
                                        false
                                }
                            )
                        }
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            // =================================================
            // NOT
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                FormLabel(
                    text =
                        "Not"
                )


                Text(
                    text =
                        "${note.length} / 1000",
                    fontSize =
                        11.sp,
                    color =
                        Color.White.copy(
                            alpha = 0.48f
                        )
                )
            }


            OutlinedTextField(
                value =
                    note,
                onValueChange = {

                    if (
                        it.length <= 1000
                    ) {

                        note =
                            it
                    }
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(
                            130.dp
                        ),
                placeholder = {

                    Text(
                        text =
                            "Bu vekil hakkında isteğe bağlı bir not ekleyin."
                    )
                },
                colors =
                    trustedContactTextFieldColors()
            )


            Spacer(
                modifier =
                    Modifier.height(
                        24.dp
                    )
            )


            // =================================================
            // EMANET ERİŞİM YETKİLERİ
            // =================================================

            Text(
                text =
                    "Emanet Erişim Yetkileri",
                fontSize =
                    17.sp,
                fontWeight =
                    FontWeight.Bold,
                color =
                    Color.White
            )


            Spacer(
                modifier =
                    Modifier.height(
                        4.dp
                    )
            )


            Text(
                text =
                    "Bu vekilin Dead Man’s Switch süreci tamamlandıktan sonra erişebileceği emanetleri tek tek seçin.",
                fontSize =
                    12.sp,
                color =
                    Color.White.copy(
                        alpha = 0.62f
                    ),
                lineHeight =
                    18.sp
            )


            Spacer(
                modifier =
                    Modifier.height(
                        10.dp
                    )
            )


            Text(
                text =
                    "${selectedVaultItemIds.size} emanet seçildi",
                fontSize =
                    12.sp,
                fontWeight =
                    FontWeight.SemiBold,
                color =
                    VaultPrimary
            )


            Spacer(
                modifier =
                    Modifier.height(
                        14.dp
                    )
            )


            // =================================================
            // ACCORDION KATEGORİLER
            // =================================================

            if (
                orderedCategories.isEmpty()
            ) {

                Surface(
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(
                            16.dp
                        ),
                    color =
                        VaultSurface.copy(
                            alpha = 0.92f
                        )
                ) {

                    Text(
                        text =
                            "Henüz atanabilecek bir emanet bulunmuyor.",
                        modifier =
                            Modifier.padding(
                                16.dp
                            ),
                        fontSize =
                            13.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.65f
                            )
                    )
                }

            } else {

                orderedCategories.forEach { category ->

                    val categoryVaultItems =
                        groupedVaultItems[
                            category
                        ].orEmpty()


                    val selectedCount =
                        categoryVaultItems.count { vaultItem ->

                            vaultItem.id in
                                    selectedVaultItemIds
                        }


                    val isExpanded =
                        category in
                                expandedCategories


                    VaultCategoryAccordion(

                        category =
                            category,

                        vaultItems =
                            categoryVaultItems,

                        selectedVaultItemIds =
                            selectedVaultItemIds,

                        selectedCount =
                            selectedCount,

                        isExpanded =
                            isExpanded,

                        onHeaderClick = {

                            expandedCategories =

                                if (
                                    isExpanded
                                ) {

                                    expandedCategories -
                                            category

                                } else {

                                    expandedCategories +
                                            category
                                }
                        },

                        onVaultItemToggle = { vaultItemId ->

                            selectedVaultItemIds =

                                if (
                                    vaultItemId in
                                    selectedVaultItemIds
                                ) {

                                    selectedVaultItemIds -
                                            vaultItemId

                                } else {

                                    selectedVaultItemIds +
                                            vaultItemId
                                }
                        }
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                10.dp
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            // =================================================
            // GÜVENLİK BİLGİSİ
            // =================================================

            InformationCard(
                title =
                    "Güvenli erişim",
                text =
                    "Bir emaneti bu vekile atamak, içeriğin hemen görüntülenebileceği anlamına gelmez. Erişim yalnızca Dead Man’s Switch ve gerekli doğrulama koşulları tamamlandıktan sonra açılır."
            )


            Spacer(
                modifier =
                    Modifier.height(
                        12.dp
                    )
            )


            InformationCard(
                title =
                    "Vekil doğrulaması",
                text =
                    "Yeni eklenen vekiller başlangıçta doğrulanmamış olarak kaydedilir. Doğrulama sistemi backend ve e-posta doğrulamasıyla birlikte bağlanacaktır."
            )


            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )


            // =================================================
            // KAYDET
            // =================================================

            Button(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(
                            54.dp
                        ),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor =
                            VaultPrimary,
                        contentColor =
                            Color.Black
                    ),
                shape =
                    RoundedCornerShape(
                        15.dp
                    ),
                onClick = {

                    hasAttemptedSubmit =
                        true


                    if (
                        isFormValid
                    ) {

                        onSaveClick(

                            trimmedFullName,

                            trimmedEmail,

                            relationship,

                            note.trim(),

                            selectedVaultItemIds.toList()
                        )
                    }
                }
            ) {

                Text(
                    text =
                        if (isEditMode) {
                            "DEĞİŞİKLİKLERİ KAYDET"
                        } else {
                            "VEKİLİ KAYDET"
                        },
                    fontSize =
                        14.sp,
                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier =
                    Modifier.height(
                        20.dp
                    )
            )
        }
    }
}


// =============================================================
// KATEGORİ ACCORDION
// =============================================================

@Composable
private fun VaultCategoryAccordion(
    category: String,
    vaultItems: List<VaultItemUiModel>,
    selectedVaultItemIds: Set<String>,
    selectedCount: Int,
    isExpanded: Boolean,
    onHeaderClick: () -> Unit,
    onVaultItemToggle: (String) -> Unit
) {

    Surface(
        modifier =
            Modifier
                .fillMaxWidth()
                .animateContentSize(),
        shape =
            RoundedCornerShape(
                18.dp
            ),
        color =
            VaultSurface.copy(
                alpha = 0.96f
            )
    ) {

        Column {

            // =================================================
            // KATEGORİ BAŞLIĞI
            // =================================================

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable {

                            onHeaderClick()
                        }
                        .padding(
                            horizontal = 15.dp,
                            vertical = 16.dp
                        ),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(
                    modifier =
                        Modifier.weight(
                            1f
                        )
                ) {

                    Text(
                        text =
                            category,
                        fontSize =
                            14.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            VaultPrimary
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                3.dp
                            )
                    )


                    Text(
                        text =
                            if (
                                selectedCount > 0
                            ) {
                                "${vaultItems.size} emanet • $selectedCount seçili"
                            } else {
                                "${vaultItems.size} emanet"
                            },
                        fontSize =
                            11.sp,
                        color =
                            if (
                                selectedCount > 0
                            ) {
                                VaultPrimary.copy(
                                    alpha = 0.80f
                                )
                            } else {
                                Color.White.copy(
                                    alpha = 0.48f
                                )
                            }
                    )
                }


                Text(
                    text =
                        if (isExpanded) {
                            "⌄"
                        } else {
                            "›"
                        },
                    fontSize =
                        if (isExpanded) {
                            21.sp
                        } else {
                            25.sp
                        },
                    color =
                        Color.White.copy(
                            alpha = 0.72f
                        )
                )
            }


            // =================================================
            // KATEGORİ İÇERİĞİ
            // =================================================

            if (
                isExpanded
            ) {

                Column(
                    modifier =
                        Modifier.padding(
                            start = 12.dp,
                            end = 12.dp,
                            bottom = 12.dp
                        )
                ) {

                    vaultItems.forEachIndexed {
                            index,
                            vaultItem ->


                        VaultPermissionRow(

                            vaultItem =
                                vaultItem,

                            checked =
                                vaultItem.id in
                                        selectedVaultItemIds,

                            onCheckedChange = {

                                onVaultItemToggle(
                                    vaultItem.id
                                )
                            }
                        )


                        if (
                            index <
                            vaultItems.lastIndex
                        ) {

                            Spacer(
                                modifier =
                                    Modifier.height(
                                        5.dp
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}


// =============================================================
// TEK EMANET SATIRI
// =============================================================

@Composable
private fun VaultPermissionRow(
    vaultItem: VaultItemUiModel,
    checked: Boolean,
    onCheckedChange: () -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable {

                    onCheckedChange()
                }
                .padding(
                    horizontal = 7.dp,
                    vertical = 9.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Checkbox(
            checked =
                checked,
            onCheckedChange = {

                onCheckedChange()
            },
            colors =
                CheckboxDefaults.colors(
                    checkedColor =
                        VaultPrimary,
                    checkmarkColor =
                        Color.Black,
                    uncheckedColor =
                        Color.White.copy(
                            alpha = 0.60f
                        )
                )
        )


        Spacer(
            modifier =
                Modifier.width(
                    9.dp
                )
        )


        Column(
            modifier =
                Modifier.weight(
                    1f
                )
        ) {

            Text(
                text =
                    vaultItem.title,
                fontSize =
                    13.sp,
                fontWeight =
                    FontWeight.SemiBold,
                color =
                    Color.White
            )


            Spacer(
                modifier =
                    Modifier.height(
                        4.dp
                    )
            )


            Text(
                text =
                    "${vaultItem.recipient ?: "Alıcı belirtilmedi"} • ${vaultItem.date}",
                fontSize =
                    11.sp,
                color =
                    Color.White.copy(
                        alpha = 0.58f
                    )
            )


            Spacer(
                modifier =
                    Modifier.height(
                        5.dp
                    )
            )


            Text(
                text =
                    if (checked) {
                        "Erişim verilecek"
                    } else {
                        "Erişim yok"
                    },
                fontSize =
                    10.sp,
                color =
                    if (checked) {
                        VaultPrimary
                    } else {
                        Color.White.copy(
                            alpha = 0.38f
                        )
                    }
            )
        }
    }
}


// =============================================================
// FORM BAŞLIĞI
// =============================================================

@Composable
private fun FormLabel(
    text: String
) {

    Text(
        text =
            text,
        modifier =
            Modifier.padding(
                bottom = 7.dp
            ),
        fontSize =
            13.sp,
        fontWeight =
            FontWeight.SemiBold,
        color =
            Color.White.copy(
                alpha = 0.82f
            )
    )
}


// =============================================================
// BİLGİ KARTI
// =============================================================

@Composable
private fun InformationCard(
    title: String,
    text: String
) {

    Surface(
        modifier =
            Modifier.fillMaxWidth(),
        shape =
            RoundedCornerShape(
                16.dp
            ),
        color =
            VaultSurface.copy(
                alpha = 0.90f
            )
    ) {

        Column(
            modifier =
                Modifier.padding(
                    15.dp
                )
        ) {

            Text(
                text =
                    title,
                fontSize =
                    13.sp,
                fontWeight =
                    FontWeight.Bold,
                color =
                    VaultPrimary
            )


            Spacer(
                modifier =
                    Modifier.height(
                        5.dp
                    )
            )


            Text(
                text =
                    text,
                fontSize =
                    11.sp,
                color =
                    Color.White.copy(
                        alpha = 0.61f
                    ),
                lineHeight =
                    17.sp
            )
        }
    }
}


// =============================================================
// TEXT FIELD RENKLERİ
// =============================================================

@Composable
private fun trustedContactTextFieldColors() =

    OutlinedTextFieldDefaults.colors(

        focusedTextColor =
            Color.White,

        unfocusedTextColor =
            Color.White,

        focusedBorderColor =
            VaultPrimary,

        unfocusedBorderColor =
            Color.White.copy(
                alpha = 0.22f
            ),

        focusedLabelColor =
            VaultPrimary,

        unfocusedLabelColor =
            Color.White.copy(
                alpha = 0.60f
            ),

        cursorColor =
            VaultPrimary,

        focusedPlaceholderColor =
            Color.White.copy(
                alpha = 0.35f
            ),

        unfocusedPlaceholderColor =
            Color.White.copy(
                alpha = 0.35f
            ),

        errorTextColor =
            Color.White
    )


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TrustedContactFormScreenPreview() {

    AfterLifeVaultTheme {

        TrustedContactFormScreen(

            existingContact =
                TrustedContactItem(
                    id =
                        "trusted_contact_preview",

                    fullName =
                        "Resul Yılmaz",

                    email =
                        "resul@example.com",

                    relationship =
                        "Arkadaş",

                    note =
                        "Gerekli durumda iletişime geçilecek vekil.",

                    verificationStatus =
                        TrustedContactVerification.PENDING,

                    date =
                        "11.11.2026",

                    assignedVaultItemIds =
                        listOf(
                            "vault_10",
                            "vault_11"
                        )
                ),

            availableVaultItems =
                demoVaultItems
        )
    }
}