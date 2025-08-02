import java.util.*;

public class GeneticAlgorithm {
    private ArrayList<Course> courses;
    private ArrayList<Room> rooms;
    private ArrayList<TimeSlot> timeSlots;
    private ArrayList<Chromosome> population;
    private int populationSize;
    private double crossoverRate;
    private double mutationRate;
    private int maxGenerations;
    private long seed;
    private Random random;
    private String crossoverMethod; // "uniform" or "two-point"

    public GeneticAlgorithm(ArrayList<Course> courses, ArrayList<Room> rooms, ArrayList<TimeSlot> timeSlots,
                            int populationSize, double crossoverRate, double mutationRate, int maxGenerations, long seed, String crossoverMethod) {
        this.courses = courses;
        this.rooms = rooms;
        this.timeSlots = timeSlots;
        this.populationSize = populationSize;
        this.crossoverRate = crossoverRate;
        this.mutationRate = mutationRate;
        this.maxGenerations = maxGenerations;
        this.seed = seed;
        this.random = new Random(seed);
        this.crossoverMethod = crossoverMethod;
        this.population = new ArrayList<>();
    }

    public void initializePopulation() {
        for (int i = 0; i < populationSize; i++) {
            Chromosome chromosome = new Chromosome(courses.size());
            for (int j = 0; j < courses.size(); j++) {
                int index = 3 * j;
                chromosome.getGenes()[index] = j;
                chromosome.getGenes()[index + 1] = random.nextInt(rooms.size());
                chromosome.getGenes()[index + 2] = random.nextInt(timeSlots.size());
            }
            population.add(chromosome);
        }
    }

    public ArrayList<ExperimentResult> evolve() {
        // Initialize variables
        initializePopulation();
        ArrayList<Chromosome> newPopulation;
        ArrayList<ExperimentResult> results = new ArrayList<>();
        Chromosome bestChromosome = null;
        double bestFitnessEver = 0.0;

        // Determine the number of elite chromosomes to carry over
        int elitismCount = (int) Math.ceil(populationSize * 0.10);

        for (int gen = 0; gen < maxGenerations; gen++) {
            evaluateFitness(); // Evaluate fitness of current population

            // Calculate best fitness, average fitness, and track the best chromosome
            double bestFitness = 0.0;
            double totalFitness = 0.0;
            for (Chromosome chromosome : population) {
                double fitness = chromosome.getFitness();
                totalFitness += fitness;
                if (fitness > bestFitness) {
                    bestFitness = fitness;
                    if (fitness > bestFitnessEver) {
                        bestFitnessEver = fitness;
                        bestChromosome = new Chromosome(chromosome);
                    }
                }
            }
            double averageFitness = totalFitness / population.size();

            // Save results for the current generation
            results.add(new ExperimentResult(gen, bestFitness, averageFitness, bestChromosome));

            System.out.println("Generation " + gen + ": Best Fitness = " + bestFitness + ", Average Fitness = " + averageFitness);

            // Create the new population
            newPopulation = new ArrayList<>();
            elitism(newPopulation, elitismCount); // Carry over elite chromosomes

            // Apply crossover and mutation to produce the next generation
            while (newPopulation.size() < populationSize) {
                Chromosome parent1 = tournamentSelection(4);
                Chromosome parent2 = tournamentSelection(4);
                if (random.nextDouble() < crossoverRate) {
                    Chromosome[] children;
                    if ("uniform".equalsIgnoreCase(crossoverMethod)) {
                        children = uniformCrossover(parent1, parent2);
                    } else {
                        children = twoPointCrossover(parent1, parent2);
                    }
                    newPopulation.add(children[0]);
                    if (newPopulation.size() < populationSize) newPopulation.add(children[1]);
                } else {
                    newPopulation.add(new Chromosome(parent1));
                    if (newPopulation.size() < populationSize) newPopulation.add(new Chromosome(parent2));
                }
            }

            // Replace the old population with the new one
            population = newPopulation;

            // Apply mutation to the new population
            mutation();
        }

        // Final output of the best solution
        System.out.println("Best Solution Fitness: " + bestFitnessEver);
        if (bestChromosome != null) {
            System.out.println("Best Solution Chromosome:");
            System.out.println(formatChromosome(bestChromosome));
        }

        // Return the results for analysis or saving to a CSV file
        return results;
    }

    private Chromosome[] uniformCrossover(Chromosome parent1, Chromosome parent2) {
        Chromosome child1 = new Chromosome(courses.size());
        Chromosome child2 = new Chromosome(courses.size());
        for (int i = 0; i < parent1.getGenes().length; i++) {
            if (random.nextBoolean()) {
                child1.getGenes()[i] = parent1.getGenes()[i];
                child2.getGenes()[i] = parent2.getGenes()[i];
            } else {
                child1.getGenes()[i] = parent2.getGenes()[i];
                child2.getGenes()[i] = parent1.getGenes()[i];
            }
        }
        return new Chromosome[]{child1, child2};
    }

    private Chromosome[] twoPointCrossover(Chromosome parent1, Chromosome parent2) {
        Chromosome child1 = new Chromosome(courses.size());
        Chromosome child2 = new Chromosome(courses.size());

        int point1 = random.nextInt(parent1.getGenes().length);
        int point2 = random.nextInt(parent1.getGenes().length);

        int start = Math.min(point1, point2);
        int end = Math.max(point1, point2);

        for (int i = 0; i < parent1.getGenes().length; i++) {
            if (i >= start && i <= end) {
                child1.getGenes()[i] = parent2.getGenes()[i];
                child2.getGenes()[i] = parent1.getGenes()[i];
            } else {
                child1.getGenes()[i] = parent1.getGenes()[i];
                child2.getGenes()[i] = parent2.getGenes()[i];
            }
        }
        return new Chromosome[]{child1, child2};
    }

    private void evaluateFitness() {
        for (Chromosome chromosome : population) {
            int conflicts = 0;
            Map<String, Integer> roomUsage = new HashMap<>();
            Map<String, Integer> professorSchedule = new HashMap<>();

            for (int i = 0; i < chromosome.getGenes().length; i += 3) {
                int courseIndex = chromosome.getGenes()[i];
                int roomIndex = chromosome.getGenes()[i + 1];
                int timeSlotIndex = chromosome.getGenes()[i + 2];

                Course course = courses.get(courseIndex);
                Room room = rooms.get(roomIndex);
                TimeSlot timeSlot = timeSlots.get(timeSlotIndex);

                if (course.getStudentCount() > room.getCapacity()) {
                    conflicts += 2;
                }

                for (int hour = 0; hour < course.getDuration(); hour++) {
                    int currentSlot = timeSlotIndex + hour;

                    String roomTimeKey = roomIndex + ":" + currentSlot;
                    roomUsage.put(roomTimeKey, roomUsage.getOrDefault(roomTimeKey, 0) + 1);
                    if (roomUsage.get(roomTimeKey) > 1) {
                        conflicts += 3;
                    }

                    String professorTimeKey = course.getProfessor() + ":" + currentSlot;
                    professorSchedule.put(professorTimeKey, professorSchedule.getOrDefault(professorTimeKey, 0) + 1);
                    if (professorSchedule.get(professorTimeKey) > 1) {
                        conflicts += 1;
                    }
                }
            }

            double fitness = 1.0 / (1 + conflicts);
            chromosome.setFitness(fitness);
        }
    }

    public String formatChromosome(Chromosome chromosome) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chromosome.getGenes().length; i += 3) {
            int courseIndex = chromosome.getGenes()[i];
            int roomIndex = chromosome.getGenes()[i + 1];
            int timeSlotIndex = chromosome.getGenes()[i + 2];

            Course course = courses.get(courseIndex);
            Room room = rooms.get(roomIndex);
            TimeSlot timeSlot = timeSlots.get(timeSlotIndex);

            sb.append(String.format(
                    "Course: %s (Prof: %s), Room: %s, Start Time: %s %02d:00, End Time: %02d:00\n",
                    course.getName(),
                    course.getProfessor(),
                    room.getName(),
                    timeSlot.getDay(),
                    timeSlot.getHour(),
                    (timeSlot.getHour() + course.getDuration()) % 24
            ));
        }
        return sb.toString();
    }

    private void mutation() {
        for (Chromosome chromosome : population) {
            if (random.nextDouble() < mutationRate) {
                int mutationPoint = random.nextInt(chromosome.getGenes().length);
                switch (mutationPoint % 3) {
                    case 0:
                        chromosome.getGenes()[mutationPoint] = random.nextInt(courses.size());
                        break;
                    case 1:
                        chromosome.getGenes()[mutationPoint] = random.nextInt(rooms.size());
                        break;
                    case 2:
                        chromosome.getGenes()[mutationPoint] = random.nextInt(timeSlots.size());
                        break;
                }
            }
        }
    }

    private void elitism(ArrayList<Chromosome> newPopulation, int elitismCount) {
        population.sort(Comparator.comparingDouble(Chromosome::getFitness).reversed());
        for (int i = 0; i < elitismCount; i++) {
            newPopulation.add(new Chromosome(population.get(i)));
        }
    }

    private Chromosome tournamentSelection(int tournamentSize) {
        ArrayList<Chromosome> tournament = new ArrayList<>();
        for (int i = 0; i < tournamentSize; i++) {
            int randomIndex = random.nextInt(population.size());
            tournament.add(population.get(randomIndex));
        }
        return Collections.max(tournament, Comparator.comparing(Chromosome::getFitness));
    }

}