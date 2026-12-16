package util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class SplitCalculator {

    /**
     * Calculates equal split shares rounded to two decimal places.
     * Any indivisible remainder cent is added to the first member's share
     * to ensure the sum matches the exact total expense amount.
     */
    public static List<BigDecimal> calculateEqualSplit(BigDecimal totalAmount, int memberCount) {
        List<BigDecimal> shares = new ArrayList<>();
        if (totalAmount == null || memberCount <= 0) {
            return shares;
        }

        BigDecimal count = BigDecimal.valueOf(memberCount);
        BigDecimal baseShare = totalAmount.divide(count, 2, RoundingMode.DOWN);
        BigDecimal remainder = totalAmount.subtract(baseShare.multiply(count));

        for (int i = 0; i < memberCount; i++) {
            if (i == 0) {
                shares.add(baseShare.add(remainder));
            } else {
                shares.add(baseShare);
            }
        }
        return shares;
    }

    /**
     * Validates whether the sum of custom shares equals the total expense amount.
     */
    public static boolean isCustomSplitValid(BigDecimal totalAmount, List<BigDecimal> customShares) {
        if (totalAmount == null || customShares == null || customShares.isEmpty()) {
            return false;
        }
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal share : customShares) {
            if (share == null || share.compareTo(BigDecimal.ZERO) < 0) {
                return false;
            }
            sum = sum.add(share);
        }
        return sum.compareTo(totalAmount) == 0;
    }

    /**
     * Calculates the remaining unassigned amount for real-time validation in the GUI.
     */
    public static BigDecimal getRemainingUnassigned(BigDecimal totalAmount, List<BigDecimal> currentShares) {
        BigDecimal sum = BigDecimal.ZERO;
        if (currentShares != null) {
            for (BigDecimal share : currentShares) {
                if (share != null) {
                    sum = sum.add(share);
                }
            }
        }
        return totalAmount.subtract(sum);
    }
}