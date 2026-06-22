package org.example;

import javax.swing.*;

public interface TradePositionTracker {
    long acceptTrade(String portfolioName, String ticker, long quantity, double price, boolean isBuy);
    boolean modifyTrade(long tradeId, String portfolioName, String ticker, long quantity, double price, boolean isBuy);
    void printPositions();
}
