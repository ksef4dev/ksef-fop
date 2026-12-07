package io.alapierre.ksef.fop;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Node;

import java.net.URL;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests the label of the {@code crd:P_6} date on FA(3) invoices. As in the KSeF visualisation,
 * on advance invoices (ZAL) and their corrections (KOR_ZAL) P_6 is the date the payment was received.
 */
class AdvanceInvoiceDateLabelTest extends AbstractStyleSheetTest {

    private static final String INVOICE_XPATH = "/fa3:Faktura";
    private static final String PAYMENT_RECEIVED_XPATH =
            "//fo:block[fo:inline[normalize-space(.) = 'Data otrzymania zapłaty:']]";
    private static final String DELIVERY_DATE_XPATH =
            "//fo:block[fo:inline[normalize-space(.) = 'Data dokonania lub zakończenia dostawy towarów lub wykonania usługi:']]";

    @Test
    void shouldLabelP6AsPaymentReceivedDateOnAdvanceInvoice() throws Exception {
        assertPaymentReceivedLabel(resource("faktury/fa3/zaliczkowa/FA_3_Przyklad_3.xml"), "2026-02-23");
    }

    @Test
    void shouldLabelP6AsPaymentReceivedDateOnAdvanceInvoiceCorrection() throws Exception {
        assertPaymentReceivedLabel(resource("AdvanceInvoiceDateLabelTest/kor_zal.xml"), "2026-02-25");
    }

    @Test
    void shouldLabelP6AsDeliveryDateOnVatInvoice() throws Exception {
        URL input = resource("faktury/fa3/podstawowa/FA_3_Przyklad_WZ.xml");

        assertNotNull(transformFa3Invoice(input, INVOICE_XPATH, DELIVERY_DATE_XPATH),
                "P_6 on a VAT invoice should be labelled as the delivery date");
        assertNull(transformFa3Invoice(input, INVOICE_XPATH, PAYMENT_RECEIVED_XPATH),
                "P_6 on a VAT invoice must not be labelled as the payment received date");
    }

    private static void assertPaymentReceivedLabel(URL input, String expectedDate) throws Exception {
        Node paymentReceived = transformFa3Invoice(input, INVOICE_XPATH, PAYMENT_RECEIVED_XPATH);

        assertNotNull(paymentReceived, "P_6 should be labelled as the payment received date");
        assertNotNull(transformFa3Invoice(input, INVOICE_XPATH,
                        PAYMENT_RECEIVED_XPATH + "[contains(., '" + expectedDate + "')]"),
                () -> "Expected P_6 date " + expectedDate + " but got: " + paymentReceived.getTextContent());
        assertNull(transformFa3Invoice(input, INVOICE_XPATH, DELIVERY_DATE_XPATH),
                "P_6 must not be labelled as the delivery date");
    }
}
