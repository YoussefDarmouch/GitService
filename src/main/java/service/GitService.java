package service;
import model.Commit;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.revwalk.RevCommit;
import java.util.regex.Pattern;
import java.util.regex.Matcher;
import org.eclipse.jgit.storage.file.FileRepositoryBuilder;
import  java.io.File;
import java.io.File;
import java.util.*;


public class GitService {
    private String repoPath ;
    public  GitService (String repoPath){
        this.repoPath=repoPath;
    }
    public  Git openRepository() throws Exception {
        File repoDir = new File(repoPath);
        Git git =Git.open(repoDir);
        return git;
    }
    public List<Commit>getCommitsByTicket(String ticketId) throws Exception{
       Git git = openRepository();
       List<Commit>result=new ArrayList<>();
       Iterable<RevCommit>logs=git.log().call();
       for (RevCommit commit : logs){
           String message = commit.getFullMessage();
           if (message.contains(ticketId)){
               Commit c =new Commit(
                       commit.getName(),
                       message,
                       commit.getAuthorIdent().getName(),
                       new Date(commit.getCommitTime()*1000l)
               );
               result.add(c);
           }
       }

  Collections.reverse(result);
       return result;


    }
    public  Map<String,List<Commit>>getCommitsByBranch()throws Exception{
        Git git = openRepository();
        Map<String,List<Commit>>result=new HashMap<>();
        Iterable<RevCommit>logs=git.log().call();
        for (RevCommit commit :logs){
            String message = commit.getFullMessage();
            String ticket = extractTicket(message);
            if(ticket!=null){
                Commit c =new Commit(
                        commit.getName(),
                        message,
                        commit.getAuthorIdent().getName(),
                        new Date (commit.getCommitTime()*1000l)
                );
                result.computeIfAbsent(ticket,k->new ArrayList<>()).add(c);

            }

        }

return  result;
    }
    public Map<String, Map<String, List<Commit>>> getTicketsByBranches(List<String> branches) throws Exception {

        Git git = openRepository();

        Map<String, Map<String, List<Commit>>> result = new HashMap<>();

        for (String branch : branches) {

            Iterable<RevCommit> logs = git.log()
                    .add(git.getRepository().resolve("refs/heads/" + branch))
                    .call();


            Map<String, List<Commit>> ticketsMap =
                    new TreeMap<>((a, b) -> {
                        int numA = Integer.parseInt(a.split("-")[1]);
                        int numB = Integer.parseInt(b.split("-")[1]);
                        return Integer.compare(numA, numB);
                    });

            for (RevCommit commit : logs) {

                String message = commit.getFullMessage().trim();

                String ticket = extractTicket(message);

                if (ticket != null) {

                    Commit c = new Commit(
                            commit.getName(),
                            message.replace("\n", " "),
                            commit.getAuthorIdent().getName(),
                            new Date(commit.getCommitTime() * 1000L)
                    );

                    ticketsMap
                            .computeIfAbsent(ticket, k -> new ArrayList<>())
                            .add(c);
                }
            }


            for (List<Commit> commits : ticketsMap.values()) {
                commits.sort(Comparator.comparing(Commit::getDate));
            }

            result.put(branch, ticketsMap);
        }

        return result;
    }
    private String extractTicket(String message) {

        Pattern p = Pattern.compile("(PROJ-\\d+)");
        Matcher m = p.matcher(message);

        if (m.find()) {
            return m.group(1);
        }

        return null;
    }

}

