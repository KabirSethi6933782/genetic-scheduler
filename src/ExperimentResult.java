public class ExperimentResult {
    private int generation;
    private double bestFitness;
    private double averageFitness;
    private Chromosome bestSolutionChromosome;

    // Constructor
    public ExperimentResult(int generation, double bestFitness, double averageFitness, Chromosome bestSolutionChromosome) {
        this.generation = generation;
        this.bestFitness = bestFitness;
        this.averageFitness = averageFitness;
        this.bestSolutionChromosome = bestSolutionChromosome;
    }

    // Getter for generation
    public int getGeneration() {
        return generation;
    }

    // Getter for best fitness
    public double getBestFitness() {
        return bestFitness;
    }

    // Getter for average fitness
    public double getAverageFitness() {
        return averageFitness;
    }

}

