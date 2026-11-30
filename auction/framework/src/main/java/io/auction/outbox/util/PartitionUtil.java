package io.auction.outbox.util;

public class PartitionUtil {

  public static int toIndex(String value, int partitionSize) {
    //
    int sum = 0;
    char[] items = value.toCharArray();
    for (int i=0; i<items.length; i++) {
        sum += items[i];
    }
    return sum % partitionSize;
  }

}
