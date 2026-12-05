package AssignmentDec1.smartbank.accounts;

public class TransactionRecord {
   public double amount;
   public String addOrReduct;
   public String name;
   TransactionRecord(String addOrReduct,double amount,String name){
       this.addOrReduct = addOrReduct;
       this.amount = amount;
       this.name = name;
   }

}
