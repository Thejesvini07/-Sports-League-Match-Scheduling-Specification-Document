package javaass2;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SportsLeagueSystem {

    // ---------- ENUMS ----------
    enum FixtureStatus { SCHEDULED, PLAYED }
    enum CardType { YELLOW, RED, PENALTY }

    // ---------- TEAM ----------
    static class Team {
        private final String id;
        private String name;
        private final List<Player> players = new ArrayList<>();
        private final List<DisciplinaryRecord> disciplineLog = new ArrayList<>();

        public Team(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public List<Player> getPlayers() { return Collections.unmodifiableList(players); }
        public List<DisciplinaryRecord> getDisciplineLog() { return Collections.unmodifiableList(disciplineLog); }

        public void addPlayer(Player p) {
            players.add(p);
        }

        public void addDisciplinary(DisciplinaryRecord d) {
            disciplineLog.add(d);
        }

        @Override
        public String toString() { return id + " - " + name + " (Players: " + players.size() + ")"; }
    }

    // ---------- PLAYER ----------
    static class Player {
        private final String id;
        private String name;
        private String position;
        private final String teamId;

        public Player(String id, String name, String position, String teamId) {
            this.id = id;
            this.name = name;
            this.position = position;
            this.teamId = teamId;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getPosition() { return position; }
        public String getTeamId() { return teamId; }

        public void setName(String name) { this.name = name; }
        public void setPosition(String position) { this.position = position; }

        @Override
        public String toString() { return id + " - " + name + " (" + position + ")"; }
    }

    // ---------- FIXTURE ----------
    static class Fixture {
        private final String id;
        private final String teamAId;
        private final String teamBId;
        private final LocalDateTime dateTime;
        private FixtureStatus status = FixtureStatus.SCHEDULED;
        private Match match = null;

        public Fixture(String id, String teamAId, String teamBId, LocalDateTime dateTime) {
            this.id = id;
            this.teamAId = teamAId;
            this.teamBId = teamBId;
            this.dateTime = dateTime;
        }

        public String getId() { return id; }
        public String getTeamAId() { return teamAId; }
        public String getTeamBId() { return teamBId; }
        public LocalDateTime getDateTime() { return dateTime; }
        public FixtureStatus getStatus() { return status; }
        public void setStatus(FixtureStatus s) { status = s; }
        public Match getMatch() { return match; }
        public void setMatch(Match m) { match = m; }

        @Override
        public String toString() {
            DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return id + ": " + teamAId + " vs " + teamBId + " @ " + dateTime.format(f) + " [" + status + "]";
        }
    }

    // ---------- MATCH & RESULT ----------
    static class Match {
        private final String fixtureId;
        private final Result result;
        private final List<String> participatingPlayerIds = new ArrayList<>();

        public Match(String fixtureId, Result result, List<String> participatingPlayerIds) {
            this.fixtureId = fixtureId;
            this.result = result;
            if (participatingPlayerIds != null) this.participatingPlayerIds.addAll(participatingPlayerIds);
        }

        public String getFixtureId() { return fixtureId; }
        public Result getResult() { return result; }
        public List<String> getParticipatingPlayerIds() { return Collections.unmodifiableList(participatingPlayerIds); }
    }

    static class Result {
        private final int goalsA;
        private final int goalsB;
        private final List<DisciplinaryRecord> disciplinaryEvents = new ArrayList<>();

        public Result(int goalsA, int goalsB) {
            this.goalsA = goalsA;
            this.goalsB = goalsB;
        }

        public int getGoalsA() { return goalsA; }
        public int getGoalsB() { return goalsB; }
        public List<DisciplinaryRecord> getDisciplinaryEvents() { return Collections.unmodifiableList(disciplinaryEvents); }
        public void addDisciplinary(DisciplinaryRecord d) { disciplinaryEvents.add(d); }
    }

    // ---------- STANDING ----------
    static class Standing implements Comparable<Standing> {
        private final String teamId;
        private int matchesPlayed = 0;
        private int wins = 0;
        private int draws = 0;
        private int losses = 0;
        private int goalsFor = 0;
        private int goalsAgainst = 0;

        public Standing(String teamId) { this.teamId = teamId; }

        public String getTeamId() { return teamId; }
        public int getPoints() { return wins * 3 + draws; }
        public int getGoalDifference() { return goalsFor - goalsAgainst; }

        public void record(int gf, int ga) {
            matchesPlayed++;
            goalsFor += gf;
            goalsAgainst += ga;
            if (gf > ga) wins++;
            else if (gf == ga) draws++;
            else losses++;
        }

        @Override
        public int compareTo(Standing o) {
            // Sort by points desc, then goal difference desc, then goalsFor desc
            if (this.getPoints() != o.getPoints()) return Integer.compare(o.getPoints(), this.getPoints());
            if (this.getGoalDifference() != o.getGoalDifference()) return Integer.compare(o.getGoalDifference(), this.getGoalDifference());
            if (this.goalsFor != o.goalsFor) return Integer.compare(o.goalsFor, this.goalsFor);
            return this.teamId.compareTo(o.teamId);
        }

        @Override
        public String toString() {
            return String.format("%-6s MP:%2d W:%2d D:%2d L:%2d GF:%3d GA:%3d GD:%3d Pts:%3d",
                    teamId, matchesPlayed, wins, draws, losses, goalsFor, goalsAgainst, getGoalDifference(), getPoints());
        }
    }

    // ---------- DISCIPLINARY ----------
    static class DisciplinaryRecord {
        private final String id;
        private final String teamId;
        private final String playerId; // optional
        private final CardType type;
        private final String description;
        private final LocalDateTime dateTime;

        public DisciplinaryRecord(String id, String teamId, String playerId, CardType type, String description, LocalDateTime dateTime) {
            this.id = id;
            this.teamId = teamId;
            this.playerId = playerId;
            this.type = type;
            this.description = description;
            this.dateTime = dateTime;
        }

        public String getId() { return id; }
        public String getTeamId() { return teamId; }
        public String getPlayerId() { return playerId; }
        public CardType getType() { return type; }
        public String getDescription() { return description; }
        public LocalDateTime getDateTime() { return dateTime; }

        @Override
        public String toString() {
            DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return id + ": [" + type + "] Team=" + teamId + (playerId != null ? " Player=" + playerId : "") + " - " + description + " @ " + dateTime.format(f);
        }
    }

    // ---------- SYSTEM MANAGER ----------
    static class LeagueManager {
        private final Map<String, Team> teams = new HashMap<>();
        private final Map<String, Player> players = new HashMap<>();
        private final Map<String, Fixture> fixtures = new HashMap<>();
        private final Map<String, Standing> standings = new HashMap<>();

        private int teamCounter = 0, playerCounter = 0, fixtureCounter = 0, discCounter = 0;

        // Create team
        public Team addTeam(String name) {
            String id = String.format("T%02d", ++teamCounter);
            Team t = new Team(id, name);
            teams.put(id, t);
            standings.put(id, new Standing(id));
            return t;
        }

        // Add player to existing team
        public Player addPlayer(String teamId, String name, String position) {
            if (!teams.containsKey(teamId)) throw new IllegalArgumentException("Team does not exist: " + teamId);
            String id = String.format("P%03d", ++playerCounter);
            Player p = new Player(id, name, position, teamId);
            players.put(id, p);
            teams.get(teamId).addPlayer(p);
            return p;
        }

        // Create fixture: ensure no clash (same team plays two matches at same time)
        public Fixture createFixture(String teamAId, String teamBId, LocalDateTime dt) {
            if (!teams.containsKey(teamAId) || !teams.containsKey(teamBId)) throw new IllegalArgumentException("Invalid team ids");
            if (teamAId.equals(teamBId)) throw new IllegalArgumentException("A team cannot play itself");
            // clash check
            for (Fixture f : fixtures.values()) {
                if (f.getDateTime().equals(dt)) {
                    if (f.getTeamAId().equals(teamAId) || f.getTeamBId().equals(teamAId) || f.getTeamAId().equals(teamBId) || f.getTeamBId().equals(teamBId)) {
                        throw new IllegalArgumentException("Fixture clash: one of the teams already has a fixture at that time");
                    }
                }
            }
            String id = String.format("F%03d", ++fixtureCounter);
            Fixture fx = new Fixture(id, teamAId, teamBId, dt);
            fixtures.put(id, fx);
            return fx;
        }

        // Record match result for a fixture
        public Match recordMatch(String fixtureId, int goalsA, int goalsB, List<String> participatingPlayerIds, List<DisciplinaryRecord> disciplinaryEvents) {
            if (!fixtures.containsKey(fixtureId)) throw new IllegalArgumentException("Fixture not found");
            Fixture fx = fixtures.get(fixtureId);
            if (fx.getStatus() == FixtureStatus.PLAYED) throw new IllegalStateException("Fixture already played");

            // Validate participating players belong to either team
            for (String pid : participatingPlayerIds) {
                if (!players.containsKey(pid)) throw new IllegalArgumentException("Player not found: " + pid);
                Player p = players.get(pid);
                if (!p.getTeamId().equals(fx.getTeamAId()) && !p.getTeamId().equals(fx.getTeamBId())) {
                    throw new IllegalArgumentException("Player " + pid + " does not belong to either team in this fixture");
                }
            }

            Result res = new Result(goalsA, goalsB);
            if (disciplinaryEvents != null) {
                for (DisciplinaryRecord d : disciplinaryEvents) {
                    res.addDisciplinary(d);
                    // add to team's log
                    if (teams.containsKey(d.getTeamId())) teams.get(d.getTeamId()).addDisciplinary(d);
                }
            }

            Match m = new Match(fixtureId, res, participatingPlayerIds);
            fx.setMatch(m);
            fx.setStatus(FixtureStatus.PLAYED);

            // Update standings
            Standing sa = standings.get(fx.getTeamAId());
            Standing sb = standings.get(fx.getTeamBId());
            sa.record(goalsA, goalsB);
            sb.record(goalsB, goalsA);

            return m;
        }

        public DisciplinaryRecord createDisciplinary(String teamId, String playerId, CardType type, String description, LocalDateTime when) {
            if (!teams.containsKey(teamId)) throw new IllegalArgumentException("Team not found: " + teamId);
            if (playerId != null && !players.containsKey(playerId)) throw new IllegalArgumentException("Player not found: " + playerId);
            String id = String.format("D%04d", ++discCounter);
            DisciplinaryRecord d = new DisciplinaryRecord(id, teamId, playerId, type, description, when);
            teams.get(teamId).addDisciplinary(d);
            return d;
        }

        // Views
        public List<Fixture> listFixtures() {
            List<Fixture> list = new ArrayList<>(fixtures.values());
            list.sort(Comparator.comparing(Fixture::getDateTime));
            return list;
        }

        public List<Standing> getLiveStandings() {
            List<Standing> s = new ArrayList<>(standings.values());
            Collections.sort(s);
            return s;
        }

        public List<DisciplinaryRecord> getDisciplineForTeam(String teamId) {
            if (!teams.containsKey(teamId)) throw new IllegalArgumentException("Unknown team");
            return teams.get(teamId).getDisciplineLog();
        }

        // Utility getters
        public Map<String, Team> getTeams() { return Collections.unmodifiableMap(teams); }
        public Map<String, Player> getPlayers() { return Collections.unmodifiableMap(players); }
        public Map<String, Fixture> getFixtures() { return Collections.unmodifiableMap(fixtures); }
        public Standing getStanding(String teamId) { return standings.get(teamId); }
    }

    // ---------- MAIN: Menu-driven ----------
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LeagueManager mgr = new LeagueManager();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        boolean running = true;
        while (running) {
            System.out.println("\n=== Sports League Menu ===");
            System.out.println("1. Add Team");
            System.out.println("2. Add Player");
            System.out.println("3. Create Fixture");
            System.out.println("4. Record Match / Update Result");
            System.out.println("5. View Fixtures");
            System.out.println("6. View Standings");
            System.out.println("7. View Disciplinary Log");
            System.out.println("8. Exit");
            System.out.print("Choose (1-8): ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        System.out.print("Team name: ");
                        String tname = sc.nextLine().trim();
                        if (tname.isEmpty()) { System.out.println("Team name cannot be empty"); break; }
                        Team t = mgr.addTeam(tname);
                        System.out.println("Added: " + t);
                        break;

                    case "2":
                        System.out.print("Team ID to add player to: ");
                        String tid = sc.nextLine().trim();
                        if (!mgr.getTeams().containsKey(tid)) { System.out.println("Unknown team id"); break; }
                        System.out.print("Player name: ");
                        String pname = sc.nextLine().trim();
                        System.out.print("Position: ");
                        String pos = sc.nextLine().trim();
                        Player p = mgr.addPlayer(tid, pname, pos);
                        System.out.println("Added: " + p + " to team " + tid);
                        break;

                    case "3":
                        System.out.print("Team A ID: ");
                        String ta = sc.nextLine().trim();
                        System.out.print("Team B ID: ");
                        String tb = sc.nextLine().trim();
                        System.out.print("Date & Time (yyyy-MM-dd HH:mm): ");
                        String dts = sc.nextLine().trim();
                        LocalDateTime dt = null;
                        try { dt = LocalDateTime.parse(dts, dtf); }
                        catch (Exception ex) { System.out.println("Invalid date format"); break; }
                        Fixture fx = mgr.createFixture(ta, tb, dt);
                        System.out.println("Fixture created: " + fx);
                        break;

                    case "4":
                        System.out.print("Fixture ID to record result for: ");
                        String fid = sc.nextLine().trim();
                        if (!mgr.getFixtures().containsKey(fid)) { System.out.println("Unknown fixture"); break; }
                        Fixture fixture = mgr.getFixtures().get(fid);
                        System.out.println("Fixture: " + fixture);
                        System.out.print("Goals for " + fixture.getTeamAId() + ": ");
                        int ga = Integer.parseInt(sc.nextLine().trim());
                        System.out.print("Goals for " + fixture.getTeamBId() + ": ");
                        int gb = Integer.parseInt(sc.nextLine().trim());

                        List<String> participants = new ArrayList<>();
                        System.out.println("Enter participating player IDs (comma separated), or blank to skip:");
                        String plist = sc.nextLine().trim();
                        if (!plist.isEmpty()) {
                            String[] parts = plist.split(",");
                            for (String s : parts) participants.add(s.trim());
                        }

                        // Disciplinary events optional
                        List<DisciplinaryRecord> devents = new ArrayList<>();
                        System.out.print("Any disciplinary events? (y/n): ");
                        String hasd = sc.nextLine().trim();
                        if (hasd.equalsIgnoreCase("y")) {
                            boolean more = true;
                            while (more) {
                                System.out.print("Team ID for event: ");
                                String dtid = sc.nextLine().trim();
                                if (!mgr.getTeams().containsKey(dtid)) { System.out.println("Unknown team id"); continue; }
                                System.out.print("Player ID (or blank if team-level): ");
                                String dpid = sc.nextLine().trim();
                                if (dpid.isEmpty()) dpid = null;
                                System.out.print("Type (YELLOW/RED/PENALTY): ");
                                String typ = sc.nextLine().trim().toUpperCase();
                                CardType ct;
                                try { ct = CardType.valueOf(typ); }
                                catch (Exception ex) { System.out.println("Invalid type"); continue; }
                                System.out.print("Description: ");
                                String desc = sc.nextLine().trim();
                                DisciplinaryRecord d = mgr.createDisciplinary(dtid, dpid, ct, desc, LocalDateTime.now());
                                devents.add(d);
                                System.out.print("Add another event? (y/n): ");
                                String ans = sc.nextLine().trim();
                                if (!ans.equalsIgnoreCase("y")) more = false;
                            }
                        }

                        Match m = mgr.recordMatch(fid, ga, gb, participants, devents);
                        System.out.println("Match recorded. Result: " + m.getResult().getGoalsA() + " - " + m.getResult().getGoalsB());
                        break;

                    case "5":
                        System.out.println("Fixtures:");
                        for (Fixture f : mgr.listFixtures()) System.out.println(f);
                        break;

                    case "6":
                        System.out.println("Standings:");
                        for (Standing s : mgr.getLiveStandings()) {
                            Team tt = mgr.getTeams().get(s.getTeamId());
                            System.out.println(String.format("%-20s %s", tt.getName(), s.toString()));
                        }
                        break;

                    case "7":
                        System.out.print("Enter Team ID to view disciplinary log (or blank for all teams): ");
                        String qtid = sc.nextLine().trim();
                        if (qtid.isEmpty()) {
                            for (Team team : mgr.getTeams().values()) {
                                System.out.println("\nTeam: " + team.getId() + " - " + team.getName());
                                for (DisciplinaryRecord d : team.getDisciplineLog()) System.out.println("  " + d);
                            }
                        } else {
                            if (!mgr.getTeams().containsKey(qtid)) { System.out.println("Unknown team"); break; }
                            System.out.println("Team: " + qtid);
                            for (DisciplinaryRecord d : mgr.getDisciplineForTeam(qtid)) System.out.println("  " + d);
                        }
                        break;

                    case "8":
                        running = false; System.out.println("Exiting..."); break;

                    default:
                        System.out.println("Invalid option");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }

        sc.close();
    }
}
