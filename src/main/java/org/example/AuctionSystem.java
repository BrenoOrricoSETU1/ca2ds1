package org.example;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.time.LocalDateTime;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;

public class AuctionSystem implements Serializable {

    private HashTable<AuctionLot> lots = new HashTable<>();
    private HashTable<Bidder> bidders = new HashTable<>();
    private HashTable<Bid> bids = new HashTable<>();
    private HashTable<CustomLinkedList<AuctionLot>> lotsByType = new HashTable<>();

    private int nextLotNumber = 1;
    private int nextBidderNumber = 1;
    private int nextBidNumber = 1;

    public AuctionLot addLot(String title, String description, String type, int year, double price, String imageUrl) {
        String lotId = "LOT" + nextLotNumber;
        nextLotNumber++;

        AuctionLot lot = new AuctionLot(lotId, title, description, type, year, price, imageUrl);
        lots.put(lotId, lot);
        addToTypeTable(lot);
        return lot;
    }

    public Bidder addBidder(String name, String address, String phone, String email) {
        String bidderId = "BIDDER" + nextBidderNumber;
        nextBidderNumber++;

        Bidder bidder = new Bidder(bidderId, name, address, phone, email);
        bidders.put(bidderId, bidder);
        return bidder;
    }

    public Bid addBid(String lotId, String bidderId, double amount) {
        return addBid(lotId, bidderId, amount, LocalDateTime.now());
    }

    // Same as above but with a chosen date/time (used by the sample data so bids have different times)
    private Bid addBid(String lotId, String bidderId, double amount, LocalDateTime dateTime) {
        AuctionLot lot = getLot(lotId);
        Bidder bidder = getBidder(bidderId);

        if (lot == null || bidder == null) {
            return null;
        }
        if (!lot.canAcceptBid(amount)) {
            return null;
        }

        String bidId = "BID" + nextBidNumber;
        nextBidNumber++;

        Bid bid = new Bid(bidId, lotId, bidderId, amount, dateTime);
        lot.addBid(bid);
        bidder.addBid(bid);
        bids.put(bidId, bid);
        return bid;
    }

    public AuctionLot getLot(String lotId) {
        if (lotId == null) {
            return null;
        }
        return lots.get(lotId);
    }

    public Bidder getBidder(String bidderId) {
        if (bidderId == null) {
            return null;
        }
        return bidders.get(bidderId);
    }

    public Bid getBid(String bidId) {
        if (bidId == null) {
            return null;
        }
        return bids.get(bidId);
    }

    public AuctionLot getLotForBid(Bid bid) {
        return getLot(bid.getLotId());
    }

    public Bidder getBidderForBid(Bid bid) {
        return getBidder(bid.getBidderId());
    }

    public CustomLinkedList<AuctionLot> getLotsByType(String type) {
        if (type == null) {
            return new CustomLinkedList<>();
        }
        CustomLinkedList<AuctionLot> list = lotsByType.get(typeKey(type));
        if (list == null) {
            return new CustomLinkedList<>();
        }
        return list;
    }

    public CustomLinkedList<AuctionLot> getAllLots() {
        return lots.values();
    }

    public CustomLinkedList<Bidder> getAllBidders() {
        return bidders.values();
    }

    public boolean sellLot(String lotId) {
        return sellLot(lotId, LocalDateTime.now());
    }

    // Same as above but with a chosen sale date/time (used by the sample data)
    private boolean sellLot(String lotId, LocalDateTime when) {
        AuctionLot lot = getLot(lotId);
        if (lot == null) {
            return false;
        }
        return lot.sell(when) != null;
    }

    public boolean withdrawLot(String lotId) {
        AuctionLot lot = getLot(lotId);
        if (lot == null) {
            return false;
        }

        for (Bid bid : lot.getBids()) {
            Bidder bidder = getBidder(bid.getBidderId());
            if (bidder != null) {
                bidder.removeBid(bid);
            }
            bids.remove(bid.getBidId());
        }

        removeFromTypeTable(lot);
        lots.remove(lotId);
        return true;
    }

    public boolean withdrawBid(String bidId) {
        Bid bid = getBid(bidId);
        if (bid == null) {
            return false;
        }

        AuctionLot lot = getLot(bid.getLotId());
        if (lot != null && !lot.removeBid(bid)) {
            return false;
        }

        Bidder bidder = getBidder(bid.getBidderId());
        if (bidder != null) {
            bidder.removeBid(bid);
        }

        bids.remove(bidId);
        return true;
    }

    public boolean editLot(String lotId, String title, String description, String type, int year, double price, String imageUrl) {
        AuctionLot lot = getLot(lotId);
        if (lot == null) {
            return false;
        }

        removeFromTypeTable(lot);
        lot.setTitle(title);
        lot.setDescription(description);
        lot.setType(type);
        lot.setYear(year);
        lot.setPrice(price);
        lot.setImageUrl(imageUrl);
        addToTypeTable(lot);
        return true;
    }

    public boolean editBidder(String bidderId, String name, String address, String phone, String email) {
        Bidder bidder = getBidder(bidderId);
        if (bidder == null) {
            return false;
        }

        bidder.setName(name);
        bidder.setAddress(address);
        bidder.setPhone(phone);
        bidder.setEmail(email);
        return true;
    }

    public int getNumberOfLots() {
        return lots.size();
    }

    public int getNumberOfBidders() {
        return bidders.size();
    }

    public int getNumberOfBids() {
        return bids.size();
    }

    private void addToTypeTable(AuctionLot lot) {
        String key = typeKey(lot.getType());
        CustomLinkedList<AuctionLot> list = lotsByType.get(key);
        if (list == null) {
            list = new CustomLinkedList<>();
            lotsByType.put(key, list);
        }
        list.add(lot);
    }

    private void removeFromTypeTable(AuctionLot lot) {
        String key = typeKey(lot.getType());
        CustomLinkedList<AuctionLot> list = lotsByType.get(key);
        if (list == null) {
            return;
        }
        list.remove(lot);
        if (list.isEmpty()) {
            lotsByType.remove(key);
        }
    }

    private String typeKey(String type) {
        if (type == null) {
            return "";
        }
        return type.trim().toLowerCase();
    }

    // ---------- Persistence (same approach as CA1: XStream to an XML file) ----------

    // XStream set up to only load my own classes (and their arrays) plus LocalDateTime.
    // Arrays are needed because HashTable stores its buckets in a HashNode[] array.
    private XStream createXStream() {
        XStream xstream = new XStream(new DomDriver());
        xstream.addPermission(type -> {
            if (type == null) {
                return false;
            }
            Class<?> check = type;
            while (check.isArray()) {
                check = check.getComponentType();
            }
            return check.getName().startsWith("org.example.") || check == LocalDateTime.class;
        });
        return xstream;
    }

    // Saves the whole system (all hash tables and ID counters) to XML.
    public void save(File file) throws IOException {
        XStream xstream = createXStream();
        try (FileWriter writer = new FileWriter(file)) {
            xstream.toXML(this, writer);
        }
    }

    // Loads the whole system from XML, replacing the current data.
    // The fields are copied across so App.auctionSystem stays the same object.
    public void load(File file) {
        XStream xstream = createXStream();
        AuctionSystem loaded = (AuctionSystem) xstream.fromXML(file);
        this.lots = loaded.lots;
        this.bidders = loaded.bidders;
        this.bids = loaded.bids;
        this.lotsByType = loaded.lotsByType;
        this.nextLotNumber = loaded.nextLotNumber;
        this.nextBidderNumber = loaded.nextBidderNumber;
        this.nextBidNumber = loaded.nextBidNumber;
    }

    // Adds example lots, bidders and bids for demos (same idea as CA1's addSampleData).
    // Covers every lot type, a range of years, sold and unsold lots, and bids spread over
    // several days so the bid listings have something to sort.
    public void addSampleData() {
        AuctionLot chair = addLot("Victorian Oak Chair", "Carved oak dining chair with original leather seat",
                "Furniture", 1880, 200, "/images/victorianchair.jpeg");
        AuctionLot table = addLot("Georgian Mahogany Table", "Mahogany drop-leaf table, seats six",
                "Furniture", 1795, 1200, "/images/mahoganytable.jpg");
        addLot("Pine Rocking Chair", "Rustic pine rocking chair, lightly restored",
                "Furniture", 1950, 90, "/images/rockingchair.jpeg");
        AuctionLot vase = addLot("Blue Ming Style Vase", "Hand painted blue and white porcelain vase",
                "Ceramics", 1700, 500, "/images/stylevase.jpg");
        addLot("Belleek Tea Set", "Six piece Belleek porcelain tea set with shamrock pattern",
                "Ceramics", 1925, 350, "/images/belleek.jpg");
        AuctionLot painting = addLot("Galway Bay at Dusk", "Oil on canvas landscape of Galway Bay",
                "Art", 1962, 800, "/images/galwaybayatdusk.jpeg");
        addLot("Dublin Street Scene", "Framed lithograph print of Grafton Street",
                "Art", 1985, 150, "/images/dublinstreetscene.jpeg");
        addLot("Silver Celtic Brooch", "Sterling silver Tara brooch replica",
                "Jewellery", 1910, 250, "/images/celticbrooch.jpg");
        AuctionLot ring = addLot("Gold Claddagh Ring", "18ct gold Claddagh ring",
                "Jewellery", 1970, 400, "/images/claddaghring.jpeg");
        AuctionLot coins = addLot("Irish Pre-Decimal Coin Set", "Complete set of Irish pre-decimal coins in case",
                "Collectables", 1968, 120, "/images/irishcoins.jpeg");
        AuctionLot clock = addLot("Brass Carriage Clock", "Brass carriage clock with key, in working order",
                "Other", 1900, 300, "/images/brassclock.jpg");

        Bidder mary = addBidder("Mary Murphy", "5 Main St, Cork", "0871112222", "mary@example.com");
        Bidder john = addBidder("John Byrne", "8 Park Ave, Dublin", "0863334444", "john@example.com");
        Bidder aoife = addBidder("Aoife Kelly", "22 Quay Rd, Galway", "0855556666", "aoife@example.com");
        Bidder sean = addBidder("Sean O'Brien", "3 Church Lane, Waterford", "0837778888", "sean@example.com");
        Bidder niamh = addBidder("Niamh Walsh", "14 Strand St, Dublin", "0899990000", "niamh@example.com");

        // Bids are placed over the last couple of weeks so they have different times
        LocalDateTime start = LocalDateTime.now().minusDays(14).withHour(10).withMinute(0).withSecond(0).withNano(0);

        // Chair: three bids, then sold to Mary
        addBid(chair.getLotId(), john.getBidderId(), 210, start);
        addBid(chair.getLotId(), aoife.getBidderId(), 230, start.plusHours(5));
        addBid(chair.getLotId(), mary.getBidderId(), 260, start.plusDays(1));
        sellLot(chair.getLotId(), start.plusDays(2));

        // Vase: bidding war, still available
        addBid(vase.getLotId(), sean.getBidderId(), 520, start.plusDays(2));
        addBid(vase.getLotId(), niamh.getBidderId(), 560, start.plusDays(3));
        addBid(vase.getLotId(), sean.getBidderId(), 600, start.plusDays(4));

        // Painting: sold to Aoife
        addBid(painting.getLotId(), mary.getBidderId(), 820, start.plusDays(3).plusHours(2));
        addBid(painting.getLotId(), aoife.getBidderId(), 900, start.plusDays(5));
        sellLot(painting.getLotId(), start.plusDays(6));

        // Ring: one bid, still available
        addBid(ring.getLotId(), john.getBidderId(), 420, start.plusDays(7));

        // Coins: sold to Sean
        addBid(coins.getLotId(), niamh.getBidderId(), 125, start.plusDays(8));
        addBid(coins.getLotId(), sean.getBidderId(), 140, start.plusDays(8).plusHours(3));
        sellLot(coins.getLotId(), start.plusDays(9));

        // Table and clock: bids, still available
        addBid(table.getLotId(), john.getBidderId(), 1250, start.plusDays(10));
        addBid(clock.getLotId(), mary.getBidderId(), 310, start.plusDays(11));
        addBid(clock.getLotId(), niamh.getBidderId(), 350, start.plusDays(12));

        // The rocking chair, tea set, print and brooch are left with no bids
    }

    // Replaces all current data with the sample data (IDs start again from LOT1, BIDDER1, BID1).
    public void loadSampleData() {
        reset();
        addSampleData();
    }

    // Clears all data back to an empty system.
    public void reset() {
        lots = new HashTable<>();
        bidders = new HashTable<>();
        bids = new HashTable<>();
        lotsByType = new HashTable<>();
        nextLotNumber = 1;
        nextBidderNumber = 1;
        nextBidNumber = 1;
    }
}
