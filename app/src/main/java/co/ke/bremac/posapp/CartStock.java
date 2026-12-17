package co.ke.bremac.posapp;

import co.ke.bremac.posapp.cart.Cart;
import co.ke.bremac.posapp.cart.NativeCheckoutPolicy;

import org.json.JSONArray;
import org.json.JSONObject;

final class CartStock {
    private CartStock() {
    }

    static void verify(BaseActivity activity, Runnable success) {
        verify(activity, false, success);
    }

    static void verify(BaseActivity activity, boolean allowExistingPayments, Runnable success) {
        try {
            String location = activity.session.locationId;
            JSONArray items = new JSONArray();
            for (Cart.Line line : activity.session.cart.lines) {
                items.put(new JSONObject().put("variation_id", line.variationId).put("quantity", line.quantity));
            }
            String snapshot = items.toString();
            activity.runAsync("Checking available stock...", () -> activity.session.api().validateStock(location, items),
                    result -> {
                        JSONArray current = new JSONArray();
                        for (Cart.Line line : activity.session.cart.lines) {
                            current.put(new JSONObject().put("variation_id", line.variationId).put("quantity", line.quantity));
                        }
                        if (!location.equals(activity.session.locationId) || !snapshot.equals(current.toString())) {
                            activity.showError("The cart or location changed. Check stock again before continuing.");
                            return;
                        }
                        JSONObject data = result.getJSONObject("data");
                        if (NativeCheckoutPolicy.requiresWebPos(data.optBoolean("native_sale_requires_web_pos", false),
                                allowExistingPayments, !activity.session.cart.payments.isEmpty())) {
                            activity.showError("Business Central pricing requires the website POS. Open POS in the app before collecting payment. Quick Sale cart items are not transferred.");
                            return;
                        }
                        JSONArray stock = data.getJSONArray("items");
                        for (Cart.Line line : activity.session.cart.lines) {
                            boolean found = false;
                            for (int i = 0; i < stock.length(); i++) {
                                JSONObject item = stock.getJSONObject(i);
                                if (item.getInt("variation_id") == line.variationId) {
                                    line.setStock(item.getBoolean("enable_stock"), !item.isNull("stock"),
                                            item.optDouble("stock", 0));
                                    found = true;
                                    break;
                                }
                            }
                            if (!found) {
                                activity.showError("The server did not return stock for " + line.name + ".");
                                return;
                            }
                        }
                        String warning = activity.session.cart.stockWarning();
                        if (!warning.isEmpty()) {
                            activity.showError(warning);
                            return;
                        }
                        success.run();
                    });
        } catch (org.json.JSONException exception) {
            activity.showError("Could not prepare the stock check: " + exception.getMessage());
        }
    }
}
