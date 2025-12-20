package org.application;

public class Statistics {
    private long integersElementCounter;
    private long floatsElementCounter;
    private long stringsElementCounter;

    private long minIntAmount;
    private long maxIntAmount;
    private long sumInt;

    private double minFloatAmount;
    private double maxFloatAmount;
    private double sumFloat;

    private long shortestStringLength;
    private long longestStringLength;

    public Statistics() {
        this.integersElementCounter = 0;
        this.floatsElementCounter = 0;
        this.stringsElementCounter = 0;
        minIntAmount = Integer.MAX_VALUE;
        maxIntAmount = Integer.MIN_VALUE;
        sumInt = 0;
        minFloatAmount = Float.MAX_VALUE;
        maxFloatAmount = Float.MIN_VALUE;
        sumFloat = 0;
        shortestStringLength = 0;
        longestStringLength = 0;
    }

    public void incrementIntegersElementCounter() {
        integersElementCounter++;
    }

    public void incrementFloatsElementCounter() {
        floatsElementCounter++;
    }

    public void incrementStringsElementCounter() {
        stringsElementCounter++;
    }

    public long getIntegersElementCounter() {
        return integersElementCounter;
    }

    public long getFloatsElementCounter() {
        return floatsElementCounter;
    }

    public long getStringsElementCounter() {
        return stringsElementCounter;
    }

    public long getLongestStringLength() {
        return longestStringLength;
    }

    public void setLongestStringLength(long longestStringLength) {
        this.longestStringLength = longestStringLength;
    }

    public long getShortestStringLength() {
        return shortestStringLength;
    }

    public void setShortestStringLength(long shortestStringLength) {
        this.shortestStringLength = shortestStringLength;
    }

    public double getSumFloat() {
        return sumFloat;
    }

    public void addToSumFloat(double sumFloat) {
        this.sumFloat = sumFloat;
    }

    public double getMaxFloatAmount() {
        return maxFloatAmount;
    }

    public void setMaxFloatAmount(double maxFloatAmount) {
        this.maxFloatAmount = maxFloatAmount;
    }

    public double getMinFloatAmount() {
        return minFloatAmount;
    }

    public void setMinFloatAmount(double minFloatAmount) {
        this.minFloatAmount = minFloatAmount;
    }

    public long getSumInt() {
        return sumInt;
    }

    public void addToSumInt(long sumInt) {
        this.sumInt += sumInt;
    }

    public long getMaxIntAmount() {
        return maxIntAmount;
    }

    public void setMaxIntAmount(long maxIntAmount) {
        this.maxIntAmount = maxIntAmount;
    }

    public long getMinIntAmount() {
        return minIntAmount;
    }

    public void setMinIntAmount(long minIntAmount) {
        this.minIntAmount = minIntAmount;
    }
}
