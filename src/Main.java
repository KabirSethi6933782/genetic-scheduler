import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try {
            Scanner input = new Scanner(System.in);

            // File inputs
            System.out.println("Enter the filename for courses data:");
            String coursesFile = input.nextLine();
            System.out.println("Enter the filename for rooms data:");
            String roomsFile = input.nextLine();
            System.out.println("Enter the filename for time slots data:");
            String timeSlotsFile = input.nextLine();

            // Crossover method input
            System.out.println("Enter the crossover method (uniform/two-point):");
            String crossoverMethod = input.nextLine();

            // Parameters input
            System.out.println("Enter the population size (e.g., 100):");
            int populationSize = Integer.parseInt(input.nextLine());
            System.out.println("Enter the crossover rate (e.g., 0.90):");
            double crossoverRate = Double.parseDouble(input.nextLine());
            System.out.println("Enter the mutation rate (e.g., 0.10):");
            double mutationRate = Double.parseDouble(input.nextLine());
            System.out.println("Enter the number of generations (e.g., 1000):");
            int maxGenerations = Integer.parseInt(input.nextLine());

            // Read input files
            ArrayList<Course> courses = readCoursesFromFile(coursesFile);
            ArrayList<Room> rooms = readRoomsFromFile(roomsFile);
            ArrayList<TimeSlot> timeSlots = readTimeSlotsFromFile(timeSlotsFile);

            // Run the GA 5 times and calculate averages
            int numberOfRuns = 5;
            double[][] bestFitnessResults = new double[maxGenerations][numberOfRuns];
            double[][] avgFitnessResults = new double[maxGenerations][numberOfRuns];

            for (int i = 0; i < numberOfRuns; i++) {
                long seed = System.currentTimeMillis();
                System.out.println("Run " + (i + 1) + " with seed: " + seed);

                GeneticAlgorithm ga = new GeneticAlgorithm(
                        courses, rooms, timeSlots, populationSize, crossoverRate, mutationRate, maxGenerations, seed, crossoverMethod);
                ArrayList<ExperimentResult> results = ga.evolve();

                for (int gen = 0; gen < results.size(); gen++) {
                    ExperimentResult result = results.get(gen);
                    bestFitnessResults[gen][i] = result.getBestFitness();
                    avgFitnessResults[gen][i] = result.getAverageFitness();
                }
            }

            // Calculate averages
            double[] avgBestFitnessPerGeneration = new double[maxGenerations];
            double[] avgPopulationFitnessPerGeneration = new double[maxGenerations];

            for (int gen = 0; gen < maxGenerations; gen++) {
                double sumBest = 0.0;
                double sumAvg = 0.0;
                for (int run = 0; run < numberOfRuns; run++) {
                    sumBest += bestFitnessResults[gen][run];
                    sumAvg += avgFitnessResults[gen][run];
                }
                avgBestFitnessPerGeneration[gen] = sumBest / numberOfRuns;
                avgPopulationFitnessPerGeneration[gen] = sumAvg / numberOfRuns;
            }

            // Ask user for CSV file name
            System.out.println("Enter the name of the CSV file to save the results (e.g., averaged_results.csv):");
            String csvFileName = input.nextLine();

            saveAveragedResultsToCSV(csvFileName, avgBestFitnessPerGeneration, avgPopulationFitnessPerGeneration);
            System.out.println("Averaged results saved to: " + csvFileName);


        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format. Please enter valid numeric values for parameters.");
        } catch (IOException e) {
            System.out.println("Error writing to CSV file: " + e.getMessage());
        }
    }

    //Read course file (eg: courses.txt, courses2.txt)
    private static ArrayList<Course> readCoursesFromFile(String filename) throws FileNotFoundException {
        ArrayList<Course> courses = new ArrayList<>();
        Scanner scanner = new Scanner(new File(filename));
        if (scanner.hasNextLine()) scanner.nextLine(); // Skip header
        while (scanner.hasNextLine()) {
            String[] data = scanner.nextLine().split(",");
            String name = data[0].trim();
            String professor = data[1].trim();
            int students = Integer.parseInt(data[2].trim());
            int duration = Integer.parseInt(data[3].trim());
            courses.add(new Course(name, professor, students, duration));
        }
        scanner.close();
        return courses;
    }

    //Reads Rooms file (eg: rooms.txt, rooms2.txt)
    private static ArrayList<Room> readRoomsFromFile(String filename) throws FileNotFoundException {
        ArrayList<Room> rooms = new ArrayList<>();
        Scanner scanner = new Scanner(new File(filename));
        if (scanner.hasNextLine()) scanner.nextLine(); // Skip header
        while (scanner.hasNextLine()) {
            String[] data = scanner.nextLine().split(",");
            String name = data[0].trim();
            int capacity = Integer.parseInt(data[1].trim());
            rooms.add(new Room(name, capacity));
        }
        scanner.close();
        return rooms;
    }

    //Reads time slot file (eg: timeslots.txt, timeslots2.txt)
    private static ArrayList<TimeSlot> readTimeSlotsFromFile(String filename) throws FileNotFoundException {
        ArrayList<TimeSlot> timeSlots = new ArrayList<>();
        Scanner scanner = new Scanner(new File(filename));
        if (scanner.hasNextLine()) scanner.nextLine(); // Skip header
        while (scanner.hasNextLine()) {
            String[] data = scanner.nextLine().split(",");
            String day = data[0].trim();
            int hour = Integer.parseInt(data[1].trim());
            timeSlots.add(new TimeSlot(day, hour));
        }
        scanner.close();
        return timeSlots;
    }

    private static void saveAveragedResultsToCSV(String fileName, double[] avgBestFitness, double[] avgPopulationFitness) throws IOException {
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write("Generation,AverageBestFitness,AveragePopulationFitness\n");
            for (int gen = 0; gen < avgBestFitness.length; gen++) {
                writer.write(gen + 1 + "," + avgBestFitness[gen] + "," + avgPopulationFitness[gen] + "\n");
            }
        }
    }
}
