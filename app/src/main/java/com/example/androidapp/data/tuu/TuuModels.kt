package com.example.androidapp.data.tuu

object TuuConfig {
    const val PACKAGE_DEV  = "com.haulmer.paymentapp.dev"
    const val PACKAGE_PROD = "com.haulmer.paymentapp"
}

data class TuuPaymentRequest(
    val amount: Int,
    val tip: Int = -1,
    val cashback: Int = -1,
    val method: Int = 0,
    val installmentsQuantity: Int = 0,
    val printVoucherOnApp: Boolean = true,
    val dteType: Int = 48,
    val extraData: TuuExtraData,
)

data class TuuExtraData(
    val taxIdnValidation: String = "",
    val exemptAmount: Int = 0,
    val netAmount: Int,
    val sourceName: String = "AppEstacionamiento",
    val sourceVersion: String = "1.0.0",
    val customFields: List<TuuCustomField> = emptyList(),
)

data class TuuCustomField(
    val name: String,
    val value: String,
    val print: Boolean = true,
)

data class TuuPaymentResponse(
    val transactionStatus: Boolean = false,
    val sequenceNumber: String = "",
    val printerVoucherCommerce: Boolean = false,
    val transactionTip: Int = 0,
    val transactionCashback: Int = 0,
)

data class TuuPaymentError(
    val errorCode: Int = -1,
    val errorMessage: String = "",
    val errorCodeOnApp: String? = null,
    val errorMessageOnApp: String? = null,
)
