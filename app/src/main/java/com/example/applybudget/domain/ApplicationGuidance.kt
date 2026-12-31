package com.example.applybudget.domain

data class GuidanceItem(
    val id: String,
    val title: String,
    val summary: String,
    val checklist: List<String>
)

object ApplicationGuidance {
    val items: List<GuidanceItem> = listOf(
        GuidanceItem(
            id = "identity",
            title = "Identity & Address Proofs",
            summary = "Keep originals and copies of accepted government IDs ready before visiting.",
            checklist = listOf(
                "Valid photo ID (passport, national ID, voter ID, or driver's license)",
                "Recent address proof (utility bill, bank statement, or rental agreement)",
                "At least 2 clear photocopies of each document"
            )
        ),
        GuidanceItem(
            id = "fees",
            title = "Official Fees & Buffer Budget",
            summary = "Verify current fees on the official portal and plan a small extra buffer.",
            checklist = listOf(
                "Check base application fee vs. fast-track / priority fee",
                "Add 10–15% buffer for printing, travel, parking, and courier",
                "Prepare accepted payment mode (card, UPI, net banking, or challan)"
            )
        ),
        GuidanceItem(
            id = "deadlines",
            title = "Deadlines & Appointments",
            summary = "Review processing timelines early so you never miss a slot or cut-off.",
            checklist = listOf(
                "Note application closing date and renewal grace period",
                "Book biometrics or verification appointments in advance",
                "Add key steps as Tasks & Milestones in your plan"
            )
        ),
        GuidanceItem(
            id = "formats",
            title = "Photos & Digital Formats",
            summary = "Avoid rejection by checking file size and photo rules before uploading.",
            checklist = listOf(
                "Confirm required photo size and plain background color",
                "Scan documents clearly in the accepted format (PDF/JPG)",
                "Keep file sizes within portal upload limits"
            )
        ),
        GuidanceItem(
            id = "verification",
            title = "Attestation & Signatures",
            summary = "Some applications need notarization, witnesses, or signed certificates.",
            checklist = listOf(
                "Check whether self-attestation or notary seal is required",
                "Confirm if a medical certificate or affidavit is mandatory",
                "Verify spellings match across all supporting documents"
            )
        ),
        GuidanceItem(
            id = "receipts",
            title = "Receipts & Tracking IDs",
            summary = "Save every confirmation so you can track progress or request refunds.",
            checklist = listOf(
                "Download and back up your submitted application PDF",
                "Record payment receipt numbers inside each expense note",
                "Save appointment slips and courier tracking IDs"
            )
        )
    )
}
