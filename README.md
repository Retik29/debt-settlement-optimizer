# Debt Settlement Optimizer

This Java project simplifies a list of trip debts into direct settlement
payments.

Input debts are recorded as:

```text
Person A owes Person B amount X
```

The program first calculates every person's net balance, then matches people who
must pay with people who must receive money.

## Walkthrough

For each transaction `[from, to, amount]`:

- subtract `amount` from `from`
- add `amount` to `to`

After this step:

- negative balance means the person must pay
- positive balance means the person must receive
- zero balance means the person is already settled

Then two lists are built:

- `debtors`: people with negative balances
- `creditors`: people with positive balances

The algorithm repeatedly settles the current debtor against the current creditor:

```text
paid = min(debtor_remaining_amount, creditor_remaining_amount)
debtor pays creditor paid
```

At least one person's balance becomes zero after each generated transaction, so
unnecessary intermediate chains are removed.

## Java Method

```java
public static List<Transaction> minimizeCashFlow(List<Transaction> transactions)
```

`Transaction` stores:

- `from`
- `to`
- `amount`

Amounts are stored as `long` to safely handle large totals.

## Complexity

Let:

- `T` be the number of original transactions
- `P` be the number of unique people

The implementation sorts people by name to keep output deterministic, so it runs
in `O(T + P log P)` time and uses `O(P)` extra space.

## Build

```powershell
javac -d out src\MinimizeCashFlow.java
```

Linux/macOS:

```bash
javac -d out src/MinimizeCashFlow.java
```

## Run

```powershell
java -cp out MinimizeCashFlow
```

Linux/macOS:

```bash
java -cp out MinimizeCashFlow
```

## Example

Input:

```java
List.of(
    new Transaction("Tom", "Jerry", 1000),
    new Transaction("Jerry", "Spike", 1000),
    new Transaction("Spike", "Tom", 500)
)
```

Output:

```text
Tom pays Spike 500
```

