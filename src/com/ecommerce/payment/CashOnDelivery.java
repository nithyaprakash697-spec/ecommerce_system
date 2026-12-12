package com.ecommerce.payment;

import com.ecommerce.exceptions.PaymentFailedException;
import com.ecommerce.utils.AppConstants;
import com.ecommerce.utils.DisplayHelper;

/**
 * Pay in cash when the order arrives. Only allowed up to a maximum order value.
 */
public class CashOnDelivery extends PaymentMethod {

    public CashOnDelivery() {
        super("Cash on Delivery");
    }

    @Override
    protected void validate(double amount) throws PaymentFailedException {
        if (amount > AppConstants.CASH_ON_DELIVERY_LIMIT) {
            throw new PaymentFailedException("Cash on Delivery is only available up to "
                    + DisplayHelper.formatMoney(AppConstants.CASH_ON_DELIVERY_LIMIT) + ".");
        }
    }

    @Override
    public String getMaskedDetails() {
        return "Pay cash on delivery";
    }
}
