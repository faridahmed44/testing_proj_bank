package org.example;

public class TransactionProcessor {


        public static boolean validateTransactionMetrics(double amount, double balance, String status, int creditScore) {
            if (!status.equals("Verified")) return false;                                   // D1
            if (!Double.isFinite(amount) || amount <= 0 || amount > balance) return false;  // D2
            if (creditScore < 600 && amount > 500.0) return false;                          // D3
            return true;
        }


}

// code in original file
// there was problems in it :
//       lets suspended and unverified accounts through
//       ignores the balance
//       accepts NaN.
//
//public static boolean validateTransactionMetrics(double amount, double balance, String status, int creditScore) {
//    // Complex decision path for white-box testing and control flow graphs
//    if (status.equals("Closed")) {
//        return false;
//    }
//    if (amount <= 0) {
//        return false;
//    }
//    if (status.equals("Suspended") && amount > 100.0) {
//        return false;
//    }
//    if (creditScore < 600 && amount > 500.0) {
//        return false;
//    }
//    return true;
//}