package com.gildedrose;

class GildedRose {
    private static final String AGED_BRIE = "Aged Brie";
    private static final String BACKSTAGE_PASS = "Backstage passes to a TAFKAL80ETC concert";
    private static final String SULFURAS = "Sulfuras, Hand of Ragnaros";
    private static final String CONJURED = "Conjured";

    private static final String FRESH_FISH = "Fresh Fish";

    private static final int MIN_QUALITY = 0;
    private static final int MAX_QUALITY = 50;
    private static final int BACKSTAGE_DOUBLE_INCREASE_DAYS = 10;
    private static final int BACKSTAGE_TRIPLE_INCREASE_DAYS = 5;

    Item[] items;

    public GildedRose(Item[] items) {
        this.items = items;
    }

    public void updateQuality() {
        for (Item item : items) {
            endOfDay(item);
        }
    }



    private void endOfDay(Item item) {
        if (isLegendary(item)) {
            return;
        }
        int qualityBefore = item.quality;
        updateItemQuality(item);
        item.sellIn = item.sellIn - 1;

        if (qualityBefore > 0 && item.quality == 0) {
            new EmailSender().send(
            "allison@gildedrose.inn",
                "Item worthless: " + item.name,
                item.name + " has reached quality 0.");
        }
    }

    private void updateItemQuality(Item item) {
        if (item.name.equals(AGED_BRIE)) {
            increaseQuality(item, hasPassedSellByDate(item) ? 2 : 1);
        } else if (item.name.equals(BACKSTAGE_PASS)) {
            updateBackstagePass(item);
        } else if (item.name.startsWith(CONJURED)) {
            decreaseQuality(item, hasPassedSellByDate(item) ? 4 : 2);
        } else if (item.name.equals(FRESH_FISH)){
            if (hasPassedSellByDate(item)) {
                item.quality = 0;     
            } else {
                decreaseQuality(item, 3);
            }
        }   else {
            decreaseQuality(item, hasPassedSellByDate(item) ? 2 : 1);
        }
    }

    private void updateBackstagePass(Item item) {
        if (hasPassedSellByDate(item)) {
            item.quality = MIN_QUALITY;
            return;
        }
        increaseQuality(item, backstagePassIncrease(item.sellIn));
    }

    private int backstagePassIncrease(int daysToConcert) {
        if (daysToConcert <= BACKSTAGE_TRIPLE_INCREASE_DAYS) {
            return 3;
        }
        if (daysToConcert <= BACKSTAGE_DOUBLE_INCREASE_DAYS) {
            return 2;
        }
        return 1;
    }

    private boolean isLegendary(Item item) {
        return item.name.equals(SULFURAS);
    }

    private boolean hasPassedSellByDate(Item item) {
        return item.sellIn <= 0;
    }

    private void increaseQuality(Item item, int amount) {
        item.quality = Math.min(MAX_QUALITY, item.quality + amount);
    }

    private void decreaseQuality(Item item, int amount) {
        item.quality = Math.max(MIN_QUALITY, item.quality - amount);
    }
}
