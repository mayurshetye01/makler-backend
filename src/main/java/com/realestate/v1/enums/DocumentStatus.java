package com.realestate.v1.enums;

public enum DocumentStatus {
    /** PDF generated, email sent, only Makler signature stamped. */
    SENT_MAKLER_SIGNED,
    /** PDF generated, email sent, both Makler + Käufer signatures stamped. */
    SENT_FULLY_SIGNED,
    /** PDF generated and saved to DB, but email delivery failed. */
    EMAIL_FAILED
}
