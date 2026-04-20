import service.GitService;
import model.Commit;
import java.util.Map;
import java.util.Arrays;
import  java.util.List;
public class Main {
    public static void main(String[] args) throws Exception {

        GitService service = new GitService("C:/Users/ucef/Desktop/jira-commit-demo");

        List<String> branches = Arrays.asList("develop", "main");

        Map<String, Map<String, List<Commit>>> data =
                service.getTicketsByBranches(branches);

        for (String branch : data.keySet()) {

            System.out.println("Branch: " + branch);

            Map<String, List<Commit>> tickets = data.get(branch);

            for (String ticket : tickets.keySet()) {

                System.out.println("  " + ticket);

                for (Commit c : tickets.get(ticket)) {
                    System.out.println("     - " + c.getMessage().replace("\n", ""));
                }
            }

            System.out.println();
        }
    }
}