package org.example;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

// Tests for sorting lots, bidders and bids
public class SorterTest {

    private CustomLinkedList<AuctionLot> lots;
    private AuctionLot chair;
    private AuctionLot vase;
    private AuctionLot painting;

    @Before
    public void setUp() {
        chair = new AuctionLot("LOT1", "oak Chair", "", "Furniture", 1880, 200, "");
        vase = new AuctionLot("LOT2", "Blue Vase", "", "ceramics", 1700, 500, "");
        painting = new AuctionLot("LOT3", "Galway Bay", "", "Art", 1962, 80, "");
        lots = new CustomLinkedList<>();
        lots.add(chair);
        lots.add(vase);
        lots.add(painting);
    }

    private void assertLotOrder(CustomLinkedList<AuctionLot> sorted, AuctionLot... expected) {
        assertEquals(expected.length, sorted.size());
        for (int i = 0; i < expected.length; i++) {
            assertSame(expected[i], sorted.get(i));
        }
    }

    @Test
    public void sortLotsByTitleIgnoresCase() {
        assertLotOrder(Sorter.sortLots(lots, "title", true), vase, painting, chair);
        assertLotOrder(Sorter.sortLots(lots, "title", false), chair, painting, vase);
    }

    @Test
    public void unknownSortFieldFallsBackToTitle() {
        assertLotOrder(Sorter.sortLots(lots, "nonsense", true), vase, painting, chair);
    }

    @Test
    public void sortLotsByYear() {
        assertLotOrder(Sorter.sortLots(lots, "year", true), vase, chair, painting);
        assertLotOrder(Sorter.sortLots(lots, "year", false), painting, chair, vase);
    }

    @Test
    public void sortLotsByTypeIgnoresCase() {
        assertLotOrder(Sorter.sortLots(lots, "type", true), painting, vase, chair);
    }

    @Test
    public void sortLotsByPrice() {
        assertLotOrder(Sorter.sortLots(lots, "price", true), painting, chair, vase);
        assertLotOrder(Sorter.sortLots(lots, "price", false), vase, chair, painting);
    }

    @Test
    public void sortingDoesNotChangeOriginalList() {
        Sorter.sortLots(lots, "price", true);
        assertLotOrder(lots, chair, vase, painting);
    }

    @Test
    public void equalValuesKeepTheirOriginalOrder() {
        AuctionLot a = new AuctionLot("A", "A", "", "Art", 1900, 100, "");
        AuctionLot b = new AuctionLot("B", "B", "", "Art", 1900, 100, "");
        CustomLinkedList<AuctionLot> same = new CustomLinkedList<>();
        same.add(a);
        same.add(b);
        assertLotOrder(Sorter.sortLots(same, "price", true), a, b);
        assertLotOrder(Sorter.sortLots(same, "price", false), a, b);
    }

    @Test
    public void sortingEmptyListGivesEmptyList() {
        assertTrue(Sorter.sortLots(new CustomLinkedList<>(), "title", true).isEmpty());
        assertTrue(Sorter.sortBidders(new CustomLinkedList<>(), "name", true).isEmpty());
        assertTrue(Sorter.sortBidsByAmountDescending(new CustomLinkedList<>()).isEmpty());
        assertTrue(Sorter.sortBidsByDateAscending(new CustomLinkedList<>()).isEmpty());
    }

    @Test
    public void sortBiddersByNameAndAddress() {
        Bidder mary = new Bidder("B1", "Mary", "5 Main St, Cork", "", "");
        Bidder john = new Bidder("B2", "john", "8 Park Ave, Dublin", "", "");
        Bidder aoife = new Bidder("B3", "Aoife", "22 Quay Rd, Galway", "", "");
        CustomLinkedList<Bidder> bidders = new CustomLinkedList<>();
        bidders.add(mary);
        bidders.add(john);
        bidders.add(aoife);

        CustomLinkedList<Bidder> byName = Sorter.sortBidders(bidders, "name", true);
        assertSame(aoife, byName.get(0));
        assertSame(john, byName.get(1));
        assertSame(mary, byName.get(2));

        CustomLinkedList<Bidder> byAddressDesc = Sorter.sortBidders(bidders, "address", false);
        assertSame(john, byAddressDesc.get(0));
        assertSame(mary, byAddressDesc.get(1));
        assertSame(aoife, byAddressDesc.get(2));
    }

    @Test
    public void sortBidsByAmountHighestFirst() {
        LocalDateTime now = LocalDateTime.of(2024, 1, 1, 10, 0);
        Bid low = new Bid("BID1", "LOT1", "B1", 100, now);
        Bid high = new Bid("BID2", "LOT1", "B2", 300, now);
        Bid mid = new Bid("BID3", "LOT1", "B3", 200, now);
        CustomLinkedList<Bid> bids = new CustomLinkedList<>();
        bids.add(low);
        bids.add(high);
        bids.add(mid);

        CustomLinkedList<Bid> sorted = Sorter.sortBidsByAmountDescending(bids);
        assertSame(high, sorted.get(0));
        assertSame(mid, sorted.get(1));
        assertSame(low, sorted.get(2));
    }

    @Test
    public void sortBidsByDateOldestFirst() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 10, 0);
        Bid third = new Bid("BID1", "LOT1", "B1", 100, start.plusDays(2));
        Bid first = new Bid("BID2", "LOT1", "B1", 100, start);
        Bid second = new Bid("BID3", "LOT1", "B1", 100, start.plusHours(3));
        CustomLinkedList<Bid> bids = new CustomLinkedList<>();
        bids.add(third);
        bids.add(first);
        bids.add(second);

        CustomLinkedList<Bid> sorted = Sorter.sortBidsByDateAscending(bids);
        assertSame(first, sorted.get(0));
        assertSame(second, sorted.get(1));
        assertSame(third, sorted.get(2));
        assertEquals(3, bids.size()); // original untouched
        assertSame(third, bids.get(0));
    }
}
