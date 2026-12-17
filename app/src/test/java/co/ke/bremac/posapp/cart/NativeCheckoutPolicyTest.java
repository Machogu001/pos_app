package co.ke.bremac.posapp.cart;

import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class NativeCheckoutPolicyTest {
    @Test
    public void onlyAllowsPaymentRecoveryWhenWebPosIsRequired() {
        assertTrue(NativeCheckoutPolicy.requiresWebPos(true, false, false));
        assertTrue(NativeCheckoutPolicy.requiresWebPos(true, false, true));
        assertTrue(NativeCheckoutPolicy.requiresWebPos(true, true, false));
        assertFalse(NativeCheckoutPolicy.requiresWebPos(true, true, true));
        assertFalse(NativeCheckoutPolicy.requiresWebPos(false, false, false));
    }

    @Test
    public void standaloneAndOlderServersAllowNativeCheckoutInAllPaymentStates() {
        boolean[] flags = {new JSONObject().optBoolean("native_sale_requires_web_pos", false), false};
        for (boolean serverRequiresWebPos : flags) {
            for (boolean completingExistingPayment : new boolean[]{false, true}) {
                for (boolean hasPayments : new boolean[]{false, true}) {
                    assertFalse(NativeCheckoutPolicy.requiresWebPos(
                            serverRequiresWebPos, completingExistingPayment, hasPayments));
                }
            }
        }
    }
}
