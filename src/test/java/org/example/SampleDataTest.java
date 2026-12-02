package org.example;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

// Tests for the demo sample data
public class SampleDataTest {

    private AuctionSystem system;

    @Before
    public void setUp() {
        system = new AuctionSystem();
        system.addSampleData();
    }

    @Test
    public void addsLotsBiddersAndBids() {
        assertEquals(11, system.getNumberOfLots());
        assertEquals(5, system.getNumberOfBidders());
        assertEquals(14, system.getNumberOfBids());
    }

    @Test
    public void includesSoldAndUnsoldLots() {
        int sold = 0;
        for (AuctionLot lot : system.getAllLots()) {
            if (lot.isSold()) {
                sold++;
                assertEquals(lot.getHighestBid().getAmount(), lot.getFinalPrice(), 0.001);
                assertTrue(lot.getHighestBid().isAccepted());
            }
        }
        assertEquals(3, sold);
    }

    @Test
    public void everyLotTypeCanBeFoundByHashing() {
        assertEquals(3, system.getLotsByType("Furniture").size());
        assertEquals(2, system.getLotsByType("Ceramics").size());
        assertEquals(2, system.getLotsByType("Art").size());
        assertEquals(2, system.getLotsByType("Jewellery").size());
        assertEquals(1, system.getLotsByType("Collectables").size());
        assertEquals(1, system.getLotsByType("Other").size());
    }

    @Test
    public void bidsHaveDifferentTimesForSorting() {
        // Mary bid on the chair, the painting and the clock on three different days
        Bidder mary = system.getBidder("BIDDER1");
        CustomLinkedList<Bid> byDate = Sorter.sortBidsByDateAscending(mary.getBids());
        assertEquals(3, byDate.size());
        assertTrue(byDate.get(0).getDateTime().isBefore(byDate.get(1).getDateTime()));
        assertTrue(byDate.get(1).getDateTime().isBefore(byDate.get(2).getDateTime()));
    }

    @Test
    public void loadSampleDataReplacesExistingData() {
        AuctionSystem other = new AuctionSystem();
        other.addLot("Old Lot", "Should be gone after loading", "Misc", 2000, 10, "");
        other.addBidder("Old Bidder", "Nowhere", "0800000000", "old@example.com");

        other.loadSampleData();

        assertEquals(11, other.getNumberOfLots());
        assertEquals(5, other.getNumberOfBidders());
        assertEquals(0, other.getLotsByType("Misc").size());
        // IDs start again from 1, so LOT1 is the first sample lot, not the old one
        assertEquals("Victorian Oak Chair", other.getLot("LOT1").getTitle());
        assertEquals("Mary Murphy", other.getBidder("BIDDER1").getName());
    }

    @Test
    public void addingTwiceKeepsIdsUnique() {
        system.addSampleData();
        assertEquals(22, system.getNumberOfLots());
        assertEquals("Victorian Oak Chair", system.getLot("LOT12").getTitle());
    }
}
