package org.example;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;

import static org.junit.Assert.*;

// Tests for saving and loading the auction system to/from XML.
public class AuctionSystemPersistenceTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder(); // gives each test a throwaway folder

    private AuctionSystem system;
    private AuctionLot chair;
    private AuctionLot vase;
    private Bidder mary;
    private Bidder john;
    private Bid winningBid;
    private Bid vaseBid;
    private File file;

    // Before each test, set up:
    // LOT1 "Oak Chair" (Furniture) - two bids, then sold to Mary at €250
    // LOT2 "Blue Vase" (Ceramics)  - one bid from John, still available
    @Before
    public void setUp() throws Exception {
        system = new AuctionSystem();
        chair = system.addLot("Oak Chair", "Victorian oak chair", "Furniture", 1880, 200, "http://example.com/chair.jpg");
        vase = system.addLot("Blue Vase", "Ming style vase", "Ceramics", 1700, 500, "");

        mary = system.addBidder("Mary Murphy", "5 Main St, Cork", "087 111 2222", "mary@example.com");
        john = system.addBidder("John Byrne", "8 Park Ave, Dublin", "086 333 4444", "john@example.com");

        system.addBid(chair.getLotId(), john.getBidderId(), 210);
        winningBid = system.addBid(chair.getLotId(), mary.getBidderId(), 250);
        system.sellLot(chair.getLotId());

        vaseBid = system.addBid(vase.getLotId(), john.getBidderId(), 520);

        file = tempFolder.newFile("test.xml");
    }

    // Saves the set-up system and loads it into a brand new AuctionSystem
    private AuctionSystem saveAndReload() throws Exception {
        system.save(file);
        AuctionSystem loaded = new AuctionSystem();
        loaded.load(file);
        return loaded;
    }

    @Test
    public void saveCreatesTheFile() throws Exception {
        system.save(file);
        assertTrue(file.exists());
        assertTrue(file.length() > 0);
    }

    @Test
    public void saveAndLoadKeepsAllCounts() throws Exception {
        AuctionSystem loaded = saveAndReload();
        assertEquals(2, loaded.getNumberOfLots());
        assertEquals(2, loaded.getNumberOfBidders());
        assertEquals(3, loaded.getNumberOfBids());
    }

    @Test
    public void lotDetailsAreKeptAndFoundByHashing() throws Exception {
        AuctionSystem loaded = saveAndReload();
        AuctionLot lot = loaded.getLot(chair.getLotId());
        assertNotNull(lot);
        assertEquals("Oak Chair", lot.getTitle());
        assertEquals("Victorian oak chair", lot.getDescription());
        assertEquals("Furniture", lot.getType());
        assertEquals(1880, lot.getYear());
        assertEquals(200, lot.getPrice(), 0.001);
        assertEquals("http://example.com/chair.jpg", lot.getImageUrl());
    }

    @Test
    public void bidderDetailsAreKeptAndFoundByHashing() throws Exception {
        AuctionSystem loaded = saveAndReload();
        Bidder bidder = loaded.getBidder(mary.getBidderId());
        assertNotNull(bidder);
        assertEquals("Mary Murphy", bidder.getName());
        assertEquals("5 Main St, Cork", bidder.getAddress());
        assertEquals("087 111 2222", bidder.getPhone());
        assertEquals("mary@example.com", bidder.getEmail());
        assertEquals(1, bidder.getBids().size());
    }

    @Test
    public void soldLotStaysSoldWithItsWinningBid() throws Exception {
        AuctionSystem loaded = saveAndReload();
        AuctionLot lot = loaded.getLot(chair.getLotId());
        assertTrue(lot.isSold());
        assertEquals(250, lot.getFinalPrice(), 0.001);
        assertEquals(chair.getSaleDate(), lot.getSaleDate());
        assertTrue(loaded.getBid(winningBid.getBidId()).isAccepted());

        // an unsold lot should still be unsold and still take higher bids only
        AuctionLot unsold = loaded.getLot(vase.getLotId());
        assertFalse(unsold.isSold());
        assertNull(loaded.addBid(vase.getLotId(), mary.getBidderId(), 500));
        assertNotNull(loaded.addBid(vase.getLotId(), mary.getBidderId(), 600));
    }

    @Test
    public void bidDateTimesAreKept() throws Exception {
        AuctionSystem loaded = saveAndReload();
        assertEquals(vaseBid.getDateTime(), loaded.getBid(vaseBid.getBidId()).getDateTime());
    }

    @Test
    public void typeLookupTableWorksAfterLoading() throws Exception {
        AuctionSystem loaded = saveAndReload();
        assertEquals(1, loaded.getLotsByType("furniture").size());
        assertEquals(1, loaded.getLotsByType("CERAMICS").size());
        assertEquals(0, loaded.getLotsByType("paintings").size());
    }

    @Test
    public void bidsAreStillSharedBetweenLotBidderAndTable() throws Exception {
        // XStream should restore one Bid object, not three separate copies,
        // so withdrawing it after loading removes it everywhere.
        AuctionSystem loaded = saveAndReload();
        Bid bid = loaded.getBid(vaseBid.getBidId());
        assertSame(bid, loaded.getLot(vase.getLotId()).getBids().get(0));
        assertSame(bid, loaded.getBidder(john.getBidderId()).getBids().get(1));

        assertTrue(loaded.withdrawBid(vaseBid.getBidId()));
        assertTrue(loaded.getLot(vase.getLotId()).getBids().isEmpty());
        assertEquals(1, loaded.getBidder(john.getBidderId()).getBids().size());
        assertNull(loaded.getBid(vaseBid.getBidId()));
    }

    @Test
    public void newIdsCarryOnAfterLoading() throws Exception {
        AuctionSystem loaded = saveAndReload();
        assertEquals("LOT3", loaded.addLot("Clock", "Grandfather clock", "Furniture", 1900, 300, "").getLotId());
        assertEquals("BIDDER3", loaded.addBidder("Anne", "Galway", "", "").getBidderId());
        assertEquals("BID4", loaded.addBid("LOT3", "BIDDER3", 310).getBidId());
    }

    @Test
    public void loadReplacesExistingData() throws Exception {
        system.save(file);

        AuctionSystem other = new AuctionSystem();
        other.addLot("Old Lot", "Should be gone after load", "Misc", 2000, 10, "");
        other.addLot("Another", "Also gone", "Misc", 2000, 10, "");
        other.addLot("Third", "Also gone", "Misc", 2000, 10, "");
        other.load(file);

        assertEquals(2, other.getNumberOfLots());
        assertEquals("Oak Chair", other.getLot("LOT1").getTitle());
        assertNull(other.getLot("LOT3"));
        assertEquals(0, other.getLotsByType("misc").size());
    }

    @Test
    public void emptySystemCanBeSavedAndLoaded() throws Exception {
        system.reset();
        AuctionSystem loaded = saveAndReload();
        assertEquals(0, loaded.getNumberOfLots());
        assertEquals(0, loaded.getNumberOfBidders());
        assertEquals("LOT1", loaded.addLot("First", "", "Misc", 2000, 1, "").getLotId());
    }

    @Test
    public void loadingMissingFileFailsAndKeepsCurrentData() {
        File missing = new File(tempFolder.getRoot(), "doesNotExist.xml");
        try {
            system.load(missing);
            fail("Loading a missing file should throw an exception");
        } catch (Exception expected) {
            // current data should be untouched
            assertEquals(2, system.getNumberOfLots());
        }
    }
}
