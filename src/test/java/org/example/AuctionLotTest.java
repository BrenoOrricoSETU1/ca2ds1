package org.example;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

// Tests for the bidding and selling rules on a single lot
public class AuctionLotTest {

    private static final LocalDateTime TIME = LocalDateTime.of(2024, 3, 15, 14, 30);

    private AuctionLot lot;

    @Before
    public void setUp() {
        lot = new AuctionLot("LOT1", "Oak Chair", "Victorian oak chair", "Furniture", 1880, 200, "");
    }

    private Bid bid(String id, double amount) {
        return new Bid(id, "LOT1", "BIDDER1", amount, TIME);
    }

    @Test
    public void newLotIsAvailableWithNoBids() {
        assertFalse(lot.isSold());
        assertNull(lot.getSaleDate());
        assertEquals(0, lot.getFinalPrice(), 0.001);
        assertNull(lot.getHighestBid());
        assertEquals("", lot.getFormattedSaleDate());
    }

    @Test
    public void firstBidMustBePositive() {
        assertFalse(lot.canAcceptBid(0));
        assertFalse(lot.canAcceptBid(-5));
        assertTrue(lot.canAcceptBid(1));
    }

    @Test
    public void eachBidMustBeatTheHighest() {
        assertTrue(lot.addBid(bid("BID1", 210)));
        assertFalse(lot.addBid(bid("BID2", 210)));
        assertFalse(lot.addBid(bid("BID3", 150)));
        assertTrue(lot.addBid(bid("BID4", 250)));
        assertEquals(2, lot.getBids().size());
        assertEquals(250, lot.getHighestBid().getAmount(), 0.001);
    }

    @Test
    public void sellingWithNoBidsFails() {
        assertNull(lot.sell(TIME));
        assertFalse(lot.isSold());
    }

    @Test
    public void sellingAcceptsTheHighestBid() {
        Bid low = bid("BID1", 210);
        Bid high = bid("BID2", 260);
        lot.addBid(low);
        lot.addBid(high);

        assertSame(high, lot.sell(TIME));
        assertTrue(lot.isSold());
        assertTrue(high.isAccepted());
        assertFalse(low.isAccepted());
        assertEquals(260, lot.getFinalPrice(), 0.001);
        assertEquals(TIME, lot.getSaleDate());
        assertEquals("15/03/2024 14:30", lot.getFormattedSaleDate());
    }

    @Test
    public void soldLotCannotBeSoldAgainOrTakeBids() {
        lot.addBid(bid("BID1", 210));
        lot.sell(TIME);
        assertNull(lot.sell(TIME.plusDays(1)));
        assertEquals(TIME, lot.getSaleDate());
        assertFalse(lot.canAcceptBid(1000));
        assertFalse(lot.addBid(bid("BID2", 1000)));
    }

    @Test
    public void winningBidCannotBeRemoved() {
        Bid losing = bid("BID1", 210);
        Bid winning = bid("BID2", 260);
        lot.addBid(losing);
        lot.addBid(winning);
        lot.sell(TIME);

        assertFalse(lot.removeBid(winning));
        assertTrue(lot.removeBid(losing));
        assertEquals(1, lot.getBids().size());
    }

    @Test
    public void removingHighestBidLowersTheBar() {
        Bid low = bid("BID1", 210);
        Bid high = bid("BID2", 260);
        lot.addBid(low);
        lot.addBid(high);
        assertTrue(lot.removeBid(high));
        assertSame(low, lot.getHighestBid());
        assertTrue(lot.canAcceptBid(220));
    }

    @Test
    public void toStringShowsStatus() {
        assertTrue(lot.toString().contains("Available"));
        lot.addBid(bid("BID1", 210));
        lot.sell(TIME);
        assertTrue(lot.toString().contains("SOLD"));
    }

    @Test
    public void bidFormatsItsDateAndShowsWinning() {
        Bid b = bid("BID1", 210);
        assertEquals("15/03/2024 14:30", b.getFormattedDateTime());
        assertFalse(b.toString().contains("WINNING"));
        b.setAccepted(true);
        assertTrue(b.toString().contains("WINNING"));
        b.setDateTime(null);
        assertEquals("", b.getFormattedDateTime());
    }
}
