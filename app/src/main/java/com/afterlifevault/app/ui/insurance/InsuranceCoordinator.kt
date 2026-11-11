package com.afterlifevault.app.ui.insurance

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.state.rememberAppState
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// =============================================================
// SİGORTA EKRANLARI
// =============================================================

private enum class InsuranceDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// SİGORTA COORDINATOR
// =============================================================

@Composable
fun InsuranceCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {

        mutableStateOf(
            InsuranceDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN SİGORTA ID
    // =========================================================

    var selectedInsuranceId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    var isEditing by remember {

        mutableStateOf(
            false
        )
    }


    // =========================================================
    // SEÇİLEN SİGORTANIN GÜNCEL HALİ
    // =========================================================

    val selectedInsurance =

        selectedInsuranceId?.let { id ->

            appState.insuranceItems
                .firstOrNull { insurance ->

                    insurance.id ==
                            id
                }
        }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (
        currentDestination
    ) {

        // =====================================================
        // LİSTE
        // =====================================================

        InsuranceDestination.LIST -> {

            InsuranceScreen(

                insuranceItems =
                    appState.insuranceItems,


                onBackClick = {

                    onBackToVault()
                },


                onAddClick = {

                    selectedInsuranceId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        InsuranceDestination.FORM
                },


                onInsuranceClick = { insurance ->

                    selectedInsuranceId =
                        insurance.id


                    isEditing =
                        false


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

                        selectedInsuranceId =
                            null


                        isEditing =
                            false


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

                        appState.removeInsurance(
                            insurance.id
                        )


                        selectedInsuranceId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            InsuranceDestination.LIST
                    }
                )

            } else {

                selectedInsuranceId =
                    null


                isEditing =
                    false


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

                        selectedInsuranceId =
                            null


                        isEditing =
                            false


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
                            selectedInsurance


                        val updatedInsurance =

                            oldInsurance.copy(

                                title =
                                    title,

                                company =
                                    company,

                                insuranceType =
                                    insuranceType,

                                policyNumber =
                                    policyNumber,

                                insuredPerson =
                                    insuredPerson,

                                recipient =
                                    recipient,

                                validityInfo =
                                    validityInfo,

                                instructions =
                                    instructions
                            )


                        appState.upsertInsurance(
                            updatedInsurance
                        )


                        selectedInsuranceId =
                            updatedInsurance.id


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

                                title =
                                    title,

                                company =
                                    company,

                                insuranceType =
                                    insuranceType,

                                policyNumber =
                                    policyNumber,

                                insuredPerson =
                                    insuredPerson,

                                recipient =
                                    recipient,

                                validityInfo =
                                    validityInfo,

                                instructions =
                                    instructions,

                                date =
                                    getCurrentInsuranceDate()
                            )


                        appState.upsertInsurance(
                            newInsurance
                        )


                        selectedInsuranceId =
                            newInsurance.id


                        isEditing =
                            false


                        currentDestination =
                            InsuranceDestination.DETAIL
                    }
                }
            )
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentInsuranceDate(): String {

    return SimpleDateFormat(
        "dd.MM.yyyy",
        Locale(
            "tr",
            "TR"
        )
    ).format(
        Date()
    )
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    name = "Insurance Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun InsuranceCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        InsuranceCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}