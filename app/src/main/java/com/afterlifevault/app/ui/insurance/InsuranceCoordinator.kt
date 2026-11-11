package com.afterlifevault.app.ui.insurance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


private enum class InsuranceDestination {
    LIST,
    DETAIL,
    FORM
}


@Composable
fun InsuranceCoordinator(
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {
        mutableStateOf(
            InsuranceDestination.LIST
        )
    }


    var selectedInsurance by remember {
        mutableStateOf<InsuranceItem?>(
            null
        )
    }


    var isEditing by remember {
        mutableStateOf(false)
    }


    val insuranceItems = remember {

        mutableStateListOf(

            InsuranceItem(
                id = "insurance_1",
                title = "Özel Sağlık Sigortam",
                company = "Allianz",
                insuranceType = "Sağlık Sigortası",
                policyNumber = "POL-123456",
                insuredPerson = "Melike Temiz",
                recipient = "Ailem",
                validityInfo = "31.12.2027 tarihine kadar geçerlidir.",
                instructions =
                    "Gerekli durumda sigorta şirketiyle iletişime geçilerek " +
                            "poliçenin kapsamı ve kullanılabilecek sağlık hizmetleri öğrenilsin.",
                date = "02.11.2026"
            ),

            InsuranceItem(
                id = "insurance_2",
                title = "Araç Sigortası",
                company = "AXA Sigorta",
                insuranceType = "Araç Sigortası",
                policyNumber = "TRF-879542",
                insuredPerson = "Melike Temiz",
                recipient = "Ailem",
                validityInfo = "Poliçe yenileme tarihi: 15.06.2027",
                instructions =
                    "Araçla ilgili işlem yapılması gerekirse poliçe numarasıyla " +
                            "sigorta şirketinden güncel teminat bilgileri öğrenilsin.",
                date = "28.10.2026"
            )
        )
    }


    when (
        currentDestination
    ) {

        // =====================================================
        // LİSTE
        // =====================================================

        InsuranceDestination.LIST -> {

            InsuranceScreen(
                insuranceItems =
                    insuranceItems,

                onBackClick = {
                    onBackToVault()
                },

                onAddClick = {

                    selectedInsurance =
                        null

                    isEditing =
                        false

                    currentDestination =
                        InsuranceDestination.FORM
                },

                onInsuranceClick = { insurance ->

                    selectedInsurance =
                        insurance

                    currentDestination =
                        InsuranceDestination.DETAIL
                }
            )
        }


        // =====================================================
        // DETAY
        // =====================================================

        InsuranceDestination.DETAIL -> {

            val insurance =
                selectedInsurance


            if (
                insurance != null
            ) {

                InsuranceDetailScreen(
                    insurance =
                        insurance,

                    onBackClick = {

                        selectedInsurance =
                            null

                        currentDestination =
                            InsuranceDestination.LIST
                    },

                    onEditClick = {

                        isEditing =
                            true

                        currentDestination =
                            InsuranceDestination.FORM
                    },

                    onDeleteClick = {

                        insuranceItems.removeAll {

                            it.id ==
                                    insurance.id
                        }


                        selectedInsurance =
                            null

                        isEditing =
                            false

                        currentDestination =
                            InsuranceDestination.LIST
                    }
                )

            } else {

                currentDestination =
                    InsuranceDestination.LIST
            }
        }


        // =====================================================
        // FORM
        // =====================================================

        InsuranceDestination.FORM -> {

            val insuranceBeingEdited =

                if (
                    isEditing
                ) {

                    selectedInsurance

                } else {

                    null
                }


            InsuranceFormScreen(
                existingInsurance =
                    insuranceBeingEdited,

                onBackClick = {

                    if (
                        isEditing &&
                        selectedInsurance != null
                    ) {

                        currentDestination =
                            InsuranceDestination.DETAIL

                    } else {

                        selectedInsurance =
                            null

                        currentDestination =
                            InsuranceDestination.LIST
                    }
                },

                onSaveClick = {
                        title,
                        company,
                        insuranceType,
                        policyNumber,
                        insuredPerson,
                        recipient,
                        validityInfo,
                        instructions ->


                    // =========================================
                    // DÜZENLE
                    // =========================================

                    if (
                        isEditing &&
                        selectedInsurance != null
                    ) {

                        val oldInsurance =
                            selectedInsurance!!


                        val updatedInsurance =
                            oldInsurance.copy(
                                title = title,
                                company = company,
                                insuranceType = insuranceType,
                                policyNumber = policyNumber,
                                insuredPerson = insuredPerson,
                                recipient = recipient,
                                validityInfo = validityInfo,
                                instructions = instructions
                            )


                        val index =
                            insuranceItems.indexOfFirst {

                                it.id ==
                                        oldInsurance.id
                            }


                        if (
                            index >= 0
                        ) {

                            insuranceItems[index] =
                                updatedInsurance
                        }


                        selectedInsurance =
                            updatedInsurance

                        isEditing =
                            false

                        currentDestination =
                            InsuranceDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ SİGORTA
                        // =====================================

                        val newInsurance =
                            InsuranceItem(
                                id =
                                    "insurance_${System.currentTimeMillis()}",
                                title = title,
                                company = company,
                                insuranceType = insuranceType,
                                policyNumber = policyNumber,
                                insuredPerson = insuredPerson,
                                recipient = recipient,
                                validityInfo = validityInfo,
                                instructions = instructions,
                                date =
                                    getCurrentInsuranceDate()
                            )


                        insuranceItems.add(
                            0,
                            newInsurance
                        )


                        selectedInsurance =
                            null

                        isEditing =
                            false

                        currentDestination =
                            InsuranceDestination.LIST
                    }
                }
            )
        }
    }
}


private fun getCurrentInsuranceDate(): String {

    val formatter =
        SimpleDateFormat(
            "dd.MM.yyyy",
            Locale(
                "tr",
                "TR"
            )
        )


    return formatter.format(
        Date()
    )
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun InsuranceCoordinatorPreview() {

    AfterLifeVaultTheme {

        InsuranceCoordinator()
    }
}