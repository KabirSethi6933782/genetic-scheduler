public class Chromosome {
    private int[] genes;
    private double fitness;

    // Standard constructor to initialize the genes array based on the number of courses
    public Chromosome(int numCourses) {
        genes = new int[3 * numCourses]; // Each course will have three integers for its gene
    }

    // Copy constructor to create a deep copy of another Chromosome
    public Chromosome(Chromosome other) {
        this.genes = new int[other.genes.length];
        this.fitness = other.fitness;
        System.arraycopy(other.genes, 0, this.genes, 0, other.genes.length);
    }

    public int[] getGenes() {
        return genes;
    }

    public double getFitness() {
        return fitness;
    }

    public void setFitness(double fitness) {
        this.fitness = fitness;
    }

}
