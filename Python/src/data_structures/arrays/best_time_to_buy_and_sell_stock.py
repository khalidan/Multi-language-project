def max_profit(self, prices: list[int]) -> int:
    max_prof = 0
    lowest_price = float('inf')
    for price in prices:
        if price < lowest_price:
            lowest_price = price
        max_prof = max(max_prof, price - lowest_price)
    return max_prof