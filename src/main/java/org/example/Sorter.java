package org.example;
public class Sorter {

    // Sorts auction lots with selection sort by title, year, type / price
    //changed to CustomLinks + inserAT method for the insertion
    public static CustomLinkedList<AuctionLot> sortLots(CustomLinkedList<AuctionLot> list, String sortBy, boolean ascending) {
        CustomLinkedList<AuctionLot> remaining = new CustomLinkedList<>();
        for (AuctionLot lot : list) {
            remaining.add(lot);
        }

        CustomLinkedList<AuctionLot> sorted = new CustomLinkedList<>();
        while (!remaining.isEmpty()) {
            AuctionLot chosen = null;
            int chosenIndex = 0;
            int index = 0;
            for (AuctionLot lot : remaining) {
                if (chosen == null) {
                    chosen = lot;
                    chosenIndex = index;
                } else {
                    int result = compareLots(lot, chosen, sortBy);
                    if (!ascending) {
                        result = -result;
                    }
                    if (result < 0) {
                        chosen = lot;
                        chosenIndex = index;
                    }
                }
                index++;
            }
            remaining.removeAt(chosenIndex);
            sorted.add(chosen);
        }
        return sorted;
    }

    private static int compareLots(AuctionLot a, AuctionLot b, String sortBy) {
        if (sortBy.equals("year")) {
            return a.getYear() - b.getYear();
        } else if (sortBy.equals("type")) {
            return a.getType().compareToIgnoreCase(b.getType());
        } else if (sortBy.equals("price")) {
            if (a.getPrice() < b.getPrice()) {
                return -1;
            } else if (a.getPrice() > b.getPrice()) {
                return 1;
            }
            return 0;
        } else {
            return a.getTitle().compareToIgnoreCase(b.getTitle());
        }
    }

    // Sorts bidders with selection sort by name or address
    public static CustomLinkedList<Bidder> sortBidders(CustomLinkedList<Bidder> list, String sortBy, boolean ascending) {
        CustomLinkedList<Bidder> remaining = new CustomLinkedList<>();
        for (Bidder bidder : list) {
            remaining.add(bidder);
        }

        CustomLinkedList<Bidder> sorted = new CustomLinkedList<>();
        while (!remaining.isEmpty()) {
            Bidder chosen = null;
            int chosenIndex = 0;
            int index = 0;
            for (Bidder bidder : remaining) {
                if (chosen == null) {
                    chosen = bidder;
                    chosenIndex = index;
                } else {
                    int result = compareBidders(bidder, chosen, sortBy);
                    if (!ascending) {
                        result = -result;
                    }
                    if (result < 0) {
                        chosen = bidder;
                        chosenIndex = index;
                    }
                }
                index++;
            }
            remaining.removeAt(chosenIndex);
            sorted.add(chosen);
        }
        return sorted;
    }

    private static int compareBidders(Bidder a, Bidder b, String sortBy) {
        if (sortBy.equals("address")) {
            return a.getAddress().compareToIgnoreCase(b.getAddress());
        } else {
            return a.getName().compareToIgnoreCase(b.getName());
        }
    }

    // Sorts bids  from highest amount to lowest
    public static CustomLinkedList<Bid> sortBidsByAmountDescending(CustomLinkedList<Bid> list) {
        CustomLinkedList<Bid> sorted = new CustomLinkedList<>();
        for (Bid current : list) {
            int position = 0;
            for (Bid placed : sorted) {
                if (placed.getAmount() < current.getAmount()) {
                    break;
                }
                position++;
            }
            sorted.insertAt(position, current);
        }
        return sorted;
    }

    // Sorts bids with insertion sort from oldest to newest
    public static CustomLinkedList<Bid> sortBidsByDateAscending(CustomLinkedList<Bid> list) {
        CustomLinkedList<Bid> sorted = new CustomLinkedList<>();
        for (Bid current : list) {
            int position = 0;
            for (Bid placed : sorted) {
                if (placed.getDateTime().isAfter(current.getDateTime())) {
                    break;
                }
                position++;
            }
            sorted.insertAt(position, current);
        }
        return sorted;
    }
}
