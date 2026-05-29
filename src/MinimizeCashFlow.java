import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MinimizeCashFlow {
    public static class Transaction {
        private final String from;
        private final String to;
        private final long amount;

        public Transaction(String from, String to, long amount) {
            if (from == null || from.isBlank()) {
                throw new IllegalArgumentException("Sender name cannot be empty.");
            }
            if (to == null || to.isBlank()) {
                throw new IllegalArgumentException("Receiver name cannot be empty.");
            }
            if (amount <= 0) {
                throw new IllegalArgumentException("Amount must be positive.");
            }

            this.from = from;
            this.to = to;
            this.amount = amount;
        }

        public String getFrom() {
            return from;
        }

        public String getTo() {
            return to;
        }

        public long getAmount() {
            return amount;
        }

        @Override
        public String toString() {
            return from + " pays " + to + " " + amount;
        }
    }

    private static class Balance {
        private final String person;
        private long amount;

        private Balance(String person, long amount) {
            this.person = person;
            this.amount = amount;
        }
    }

    public static List<Transaction> minimizeCashFlow(List<Transaction> transactions) {
        Map<String, Long> netBalance = new HashMap<>();

        for (Transaction transaction : transactions) {
            netBalance.put(
                transaction.getFrom(),
                netBalance.getOrDefault(transaction.getFrom(), 0L) - transaction.getAmount()
            );
            netBalance.put(
                transaction.getTo(),
                netBalance.getOrDefault(transaction.getTo(), 0L) + transaction.getAmount()
            );
        }

        List<Balance> debtors = new ArrayList<>();
        List<Balance> creditors = new ArrayList<>();

        for (Map.Entry<String, Long> entry : netBalance.entrySet()) {
            String person = entry.getKey();
            long balance = entry.getValue();

            if (balance < 0) {
                debtors.add(new Balance(person, -balance));
            } else if (balance > 0) {
                creditors.add(new Balance(person, balance));
            }
        }

        Comparator<Balance> byName = Comparator.comparing(balance -> balance.person);
        debtors.sort(byName);
        creditors.sort(byName);

        List<Transaction> optimizedTransactions = new ArrayList<>();
        int debtorIndex = 0;
        int creditorIndex = 0;

        while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {
            Balance debtor = debtors.get(debtorIndex);
            Balance creditor = creditors.get(creditorIndex);

            long settledAmount = Math.min(debtor.amount, creditor.amount);
            optimizedTransactions.add(new Transaction(debtor.person, creditor.person, settledAmount));

            debtor.amount -= settledAmount;
            creditor.amount -= settledAmount;

            if (debtor.amount == 0) {
                debtorIndex++;
            }
            if (creditor.amount == 0) {
                creditorIndex++;
            }
        }

        return optimizedTransactions;
    }

    private static boolean allBalancesSettleToZero(
        List<Transaction> original,
        List<Transaction> optimized
    ) {
        Map<String, Long> balance = new HashMap<>();

        for (Transaction transaction : original) {
            balance.put(
                transaction.getFrom(),
                balance.getOrDefault(transaction.getFrom(), 0L) - transaction.getAmount()
            );
            balance.put(
                transaction.getTo(),
                balance.getOrDefault(transaction.getTo(), 0L) + transaction.getAmount()
            );
        }

        for (Transaction transaction : optimized) {
            balance.put(
                transaction.getFrom(),
                balance.getOrDefault(transaction.getFrom(), 0L) + transaction.getAmount()
            );
            balance.put(
                transaction.getTo(),
                balance.getOrDefault(transaction.getTo(), 0L) - transaction.getAmount()
            );
        }

        for (long amount : balance.values()) {
            if (amount != 0) {
                return false;
            }
        }

        return true;
    }

    private static void printResult(String title, List<Transaction> original) {
        List<Transaction> optimized = minimizeCashFlow(original);

        System.out.println(title);
        for (Transaction transaction : optimized) {
            System.out.println(transaction);
        }
        System.out.println("Number of transactions: " + optimized.size());
        System.out.println("Valid settlement: " + (allBalancesSettleToZero(original, optimized) ? "yes" : "no"));
        System.out.println();
    }

    public static void main(String[] args) {
        List<Transaction> example1 = List.of(
            new Transaction("Tom", "Jerry", 1000),
            new Transaction("Jerry", "Spike", 1000),
            new Transaction("Spike", "Tom", 500)
        );

        List<Transaction> example2 = List.of(
            new Transaction("Alice", "Bob", 4000),
            new Transaction("Bob", "Charlie", 2000),
            new Transaction("Charlie", "David", 1000),
            new Transaction("David", "Alice", 500)
        );

        printResult("Example 1 optimized transactions:", example1);
        printResult("Example 2 optimized transactions:", example2);
    }
}

