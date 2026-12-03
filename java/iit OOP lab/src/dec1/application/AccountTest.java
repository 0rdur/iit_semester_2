package dec1.application;
import dec1.smartbank.BoroAccount.Account;

public class AccountTest {
        public static void main(String[] args) {
            Account account = new Account("SB1002", "Maryam", 75000, 2468);

            account.verifyAccount(); // Compilation error
        }
    }

