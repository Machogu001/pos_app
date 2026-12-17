package co.ke.bremac.posapp.cart;

public final class NativeCheckoutPolicy {
    private NativeCheckoutPolicy() {
    }

    public static boolean requiresWebPos(boolean serverRequiresWebPos, boolean completingExistingPayment,
                                         boolean hasPayments) {
        return serverRequiresWebPos && !(completingExistingPayment && hasPayments);
    }
}
