package org.example;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

// Tests for adding, editing, withdrawing, bidding and selling in the auction system
public class AuctionSystemTest {

    private AuctionSystem system;
    private AuctionLot chair;
    private AuctionLot vase;
    private Bidder mary;
    private Bidder john;

    @Before
    public void setUp() {
        system = new AuctionSystem();
        chair = system.addLot("Oak Chair", "Victorian oak chair", "Furniture", 1880, 200, "");
        vase = system.addLot("Blue Vase", "Ming style vase", "Ceramics", 1700, 500, "");
        mary = system.addBidder("Mary Murphy", "5 Main St, Cork", "0871112222", "mary@example.com");
        john = system.addBidder("John Byrne", "8 Park Ave, Dublin", "0863334444", "john@example.com");
    }

    // ---------- Adding ----------

    @Test
    public void idsAreGeneratedInOrder() {
        assertEquals("LOT1", chair.getLotId());
        assertEquals("LOT2", vase.getLotId());
        assertEquals("BIDDER1", mary.getBidderId());
        assertEquals("BIDDER2", john.getBidderId());
        assertEquals("BID1", system.addBid("LOT1", "BIDDER1", 210).getBidId());
        assertEquals("BID2", system.addBid("LOT1", "BIDDER2", 220).getBidId());
    }

    @Test
    public void addedItemsCanBeFound() {
        assertSame(chair, system.getLot("LOT1"));
        assertSame(mary, system.getBidder("BIDDER1"));
        assertEquals(2, system.getNumberOfLots());
        assertEquals(2, system.getNumberOfBidders());
        assertEquals(2, system.getAllLots().size());
        assertEquals(2, system.getAllBidders().size());
    }

    @Test
    public void lookupsWithNullOrUnknownIdsReturnNull() {
        assertNull(system.getLot(null));
        assertNull(system.getBidder(null));
        assertNull(system.getBid(null));
        assertNull(system.getLot("LOT99"));
        assertNull(system.getBidder("BIDDER99"));
        assertNull(system.getBid("BID99"));
    }

    // ---------- Bidding ----------

    @Test
    public void bidIsLinkedToLotBidderAndTable() {
        Bid bid = system.addBid("LOT1", "BIDDER1", 210);
        assertNotNull(bid);
        assertSame(bid, system.getBid(bid.getBidId()));
        assertTrue(chair.getBids().contains(bid));
        assertTrue(mary.getBids().contains(bid));
        assertSame(chair, system.getLotForBid(bid));
        assertSame(mary, system.getBidderForBid(bid));
        assertEquals(1, system.getNumberOfBids());
    }

    @Test
    public void bidOnUnknownLotOrBidderIsRejected() {
        assertNull(system.addBid("LOT99", "BIDDER1", 210));
        assertNull(system.addBid("LOT1", "BIDDER99", 210));
        assertEquals(0, system.getNumberOfBids());
    }

    @Test
    public void lowBidIsRejectedAndDoesNotUseAnId() {
        system.addBid("LOT1", "BIDDER1", 210);
        assertNull(system.addBid("LOT1", "BIDDER2", 200));
        assertEquals(1, system.getNumberOfBids());
        assertEquals(0, john.getBids().size());
        // the rejected bid should not have used up BID2
        assertEquals("BID2", system.addBid("LOT1", "BIDDER2", 230).getBidId());
    }

    // ---------- Selling ----------

    @Test
    public void sellLotAcceptsHighestBid() {
        system.addBid("LOT1", "BIDDER1", 210);
        Bid winning = system.addBid("LOT1", "BIDDER2", 260);
        assertTrue(system.sellLot("LOT1"));
        assertTrue(chair.isSold());
        assertTrue(winning.isAccepted());
        assertEquals(260, chair.getFinalPrice(), 0.001);
        assertNotNull(chair.getSaleDate());
    }

    @Test
    public void sellLotFailsWithNoBidsUnknownLotOrAlreadySold() {
        assertFalse(system.sellLot("LOT1"));
        assertFalse(system.sellLot("LOT99"));
        system.addBid("LOT1", "BIDDER1", 210);
        assertTrue(system.sellLot("LOT1"));
        assertFalse(system.sellLot("LOT1"));
    }

    @Test
    public void soldLotRejectsNewBids() {
        system.addBid("LOT1", "BIDDER1", 210);
        system.sellLot("LOT1");
        assertNull(system.addBid("LOT1", "BIDDER2", 1000));
    }

    // ---------- Withdrawing ----------

    @Test
    public void withdrawBidRemovesItEverywhere() {
        Bid bid = system.addBid("LOT1", "BIDDER1", 210);
        assertTrue(system.withdrawBid(bid.getBidId()));
        assertNull(system.getBid(bid.getBidId()));
        assertTrue(chair.getBids().isEmpty());
        assertTrue(mary.getBids().isEmpty());
        assertEquals(0, system.getNumberOfBids());
    }

    @Test
    public void withdrawUnknownBidFails() {
        assertFalse(system.withdrawBid("BID99"));
        assertFalse(system.withdrawBid(null));
    }

    @Test
    public void winningBidCannotBeWithdrawn() {
        Bid bid = system.addBid("LOT1", "BIDDER1", 210);
        system.sellLot("LOT1");
        assertFalse(system.withdrawBid(bid.getBidId()));
        assertSame(bid, system.getBid(bid.getBidId()));
        assertTrue(mary.getBids().contains(bid));
    }

    @Test
    public void withdrawLotRemovesLotAndItsBids() {
        Bid maryBid = system.addBid("LOT1", "BIDDER1", 210);
        Bid johnBid = system.addBid("LOT1", "BIDDER2", 220);
        Bid otherLotBid = system.addBid("LOT2", "BIDDER2", 520);

        assertTrue(system.withdrawLot("LOT1"));
        assertNull(system.getLot("LOT1"));
        assertNull(system.getBid(maryBid.getBidId()));
        assertNull(system.getBid(johnBid.getBidId()));
        assertTrue(mary.getBids().isEmpty());
        assertEquals(1, john.getBids().size());
        assertSame(otherLotBid, system.getBid(otherLotBid.getBidId()));
        assertEquals(0, system.getLotsByType("Furniture").size());
        assertEquals(1, system.getNumberOfLots());
        assertEquals(1, system.getNumberOfBids());
    }

    @Test
    public void withdrawUnknownLotFails() {
        assertFalse(system.withdrawLot("LOT99"));
        assertFalse(system.withdrawLot(null));
    }

    // ---------- Editing ----------

    @Test
    public void editLotUpdatesDetails() {
        assertTrue(system.editLot("LOT1", "Pine Chair", "Rustic", "Furniture", 1950, 90, "http://img"));
        assertEquals("Pine Chair", chair.getTitle());
        assertEquals("Rustic", chair.getDescription());
        assertEquals(1950, chair.getYear());
        assertEquals(90, chair.getPrice(), 0.001);
        assertEquals("http://img", chair.getImageUrl());
        assertEquals(1, system.getLotsByType("Furniture").size());
    }

    @Test
    public void editLotChangingTypeMovesItInTypeTable() {
        system.editLot("LOT1", "Oak Chair", "", "Art", 1880, 200, "");
        assertEquals(0, system.getLotsByType("Furniture").size());
        assertEquals(1, system.getLotsByType("Art").size());
        assertSame(chair, system.getLotsByType("art").get(0));
    }

    @Test
    public void editUnknownLotOrBidderFails() {
        assertFalse(system.editLot("LOT99", "x", "x", "x", 2000, 1, ""));
        assertFalse(system.editBidder("BIDDER99", "x", "x", "x", "x"));
    }

    @Test
    public void editBidderUpdatesDetails() {
        assertTrue(system.editBidder("BIDDER1", "Mary Walsh", "1 New Rd, Limerick", "0800000000", "mw@example.com"));
        assertEquals("Mary Walsh", mary.getName());
        assertEquals("1 New Rd, Limerick", mary.getAddress());
        assertEquals("0800000000", mary.getPhone());
        assertEquals("mw@example.com", mary.getEmail());
    }

    // ---------- Type lookup ----------

    @Test
    public void typeLookupIgnoresCaseAndSpaces() {
        system.addLot("Pine Table", "", "  furniture ", 1950, 90, "");
        assertEquals(2, system.getLotsByType("FURNITURE").size());
        assertEquals(2, system.getLotsByType(" Furniture").size());
    }

    @Test
    public void typeLookupWithUnknownOrNullTypeIsEmpty() {
        assertTrue(system.getLotsByType("Paintings").isEmpty());
        assertTrue(system.getLotsByType(null).isEmpty());
    }

    // ---------- Reset ----------

    @Test
    public void resetClearsEverythingAndRestartsIds() {
        system.addBid("LOT1", "BIDDER1", 210);
        system.reset();
        assertEquals(0, system.getNumberOfLots());
        assertEquals(0, system.getNumberOfBidders());
        assertEquals(0, system.getNumberOfBids());
        assertTrue(system.getLotsByType("Furniture").isEmpty());
        assertEquals("LOT1", system.addLot("New", "", "Art", 2000, 1, "").getLotId());
    }
}
