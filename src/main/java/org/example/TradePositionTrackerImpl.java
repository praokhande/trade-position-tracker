package org.example;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class TradePositionTrackerImpl implements TradePositionTracker {
    ConcurrentMap<Long, Trade> tradeCache;

    public TradePositionTrackerImpl() {
        tradeCache = new ConcurrentHashMap<Long, Trade>();
    }
    //position == cost of the trade , ticker --> qty , ticker --> cost, portfolio --> <tickers>
    @Override
    public long acceptTrade(String portfolioName, String ticker, long quantity, double price, boolean isBuy) {

        Trade trade = new Trade(portfolioName, ticker, IdGenerator.generateId(), quantity, price, isBuy);
        tradeCache.put(trade.getTradeId(), trade);
        return trade.getTradeId();
    }

    @Override
    public boolean modifyTrade(long tradeId, String portfolioName, String ticker, long quantity, double price, boolean isBuy) {
        Trade trade = tradeCache.get(tradeId);

        if(trade != null) {
            trade.update(portfolioName, ticker, quantity, price, isBuy);
            return true;
        }
        return false;
    }

    @Override
    public void printPositions() {
        Map<String, Map<String, Value>> portfolioMap = new HashMap<>();
        for (Trade trade : tradeCache.values()) {
            Map<String, Value> tickerMap = portfolioMap.computeIfAbsent(trade.getPortfolioName(), k -> new HashMap<String, Value>());
            tickerMap.merge(trade.ticker, new Value(trade.isBuy()? trade.getQty() : -trade.getQty(), trade.getPrice()), Value::merge);
        }

        System.out.println("Current Positions:");
        System.out.println("==================");
        if (portfolioMap.isEmpty()) {
            System.out.println("No positions found.");
        } else {
            for (Map.Entry<String, Map<String, Value>> entry : portfolioMap.entrySet()) {
                for (Map.Entry<String, Value> tickerEntry: entry.getValue().entrySet()) {
                    Value position = tickerEntry.getValue();
                    System.out.printf("Portfolio=%s Ticker=%s Qty=%d AvgPrice=%.2f%n",
                            entry.getKey(),
                            tickerEntry.getKey(),
                            position.quantity,
                            position.price);
                }
            }
        }
    }
}

final class Value {
    long quantity;
    double price;

    Value(long quantity, double price) {
        this.quantity = quantity;
        this.price = price;
    }

    Value merge(Value val) {
        this.quantity += val.quantity;
        this.price += (val.price * val.quantity);
        return this;
    }
}
@Getter
class Trade {

    public Trade(String portfolioName, String ticker, long tradeId, long qty, double price, boolean isBuy) {
        this.portfolioName = portfolioName;
        this.ticker = ticker;
        this.tradeId = tradeId;
        this.qty = qty;
        this.price = price;
        this.isBuy = isBuy;
    }

    String ticker;
    long tradeId;
    long qty;
    double price;
    boolean isBuy;
    String portfolioName;

    public void update(String portfolioName, String ticker, long quantity, double price, boolean isBuy) {
        this.portfolioName = portfolioName;
        this.ticker = ticker;
        this.qty = quantity;
        this.price = price;
        this.isBuy = isBuy;
    }
}

