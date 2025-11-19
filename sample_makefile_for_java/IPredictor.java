/**
 * This is the abstract class the represents the commmon functionality among the specific Predictor classes.
 * Each specific predictor class will inherit from this class. 
 */
abstract class IPredictor
{
    // This is the number of predictions
    protected int _theNumberOfPredictions;

    // This is the number of mispredicitons
    protected int _theNumberOfMispredictions;

    // This is the max number the counter can reach
    protected int _theMax;

    // Use this variable to predict if a branch is taken if the value is >= this value
    protected int _theTakenPrediction;

    // This method will be implement rather or not the to take or not take a branch.
    public abstract void predict(String program_counter, boolean outcome);

    // This method will be used to print out the counter of specific predictor
    public abstract void printFinalContentToScreen();

    public int getTheNumberOfPredictions()
    {
        return _theNumberOfPredictions;
    }
    
    public int getTheNumberOfMispredictions()
    {
        return _theNumberOfMispredictions;
    }
}