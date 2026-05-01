package arrays;

public class BestTimeToBuyAndSellStock {
    public int maxProfit(int[] prices) {
        int maxProfit = 0, lowestPrice = Integer.MAX_VALUE;
        for (int price : prices) {
            if (price < lowestPrice) {
                lowestPrice = price;
            }
            maxProfit = Math.max(maxProfit, price - lowestPrice);
        }
        return maxProfit;
    }
}
