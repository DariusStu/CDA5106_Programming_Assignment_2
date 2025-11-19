import java.lang.Math;

/**
 * This class represents a bimodal branch predictor. This class inherits from IPredictor
 */
public class BimodalPredictor extends IPredictor
{
    // The number of PC bits used to index the bimodal table.
    int m;
    int[] _theCounters;

    public BimodalPredictor(int incoming_pc_bits)
    {
        // Initialize variables
        this.m = incoming_pc_bits;
        this._theNumberOfPredictions = 0;
        this._theNumberOfMispredictions = 0;

        // Initialize the size of the counter array
        this._theCounters = new int[(int) Math.pow(2, incoming_pc_bits)];

        // Note: the max number the counter can reach is 7
        this._theMax = 7;

        /**
         * This was take from the instruction pdf we were given. 
         * If the counter value is greater than or equal to 4, then the branch is predicted taken, 
         * else it is predicted not-taken.
         */ 
        this._theTakenPrediction = 4;

        for (int counterIndex = 0; counterIndex < _theCounters.length; counterIndex++)
        {
            // All entries in the prediction table should be initialized to 4 ("weakly taken").
            _theCounters[counterIndex] = 4;
        }
    }

    public void predict(String program_counter, boolean outcome)
    {
        // Increment the number of predictions
        this._theNumberOfPredictions++;

        // Compute the counterIndex
        Long value = Long.decode("0x" + program_counter);
        int counterIndex = (int) (value / 4) % _theCounters.length;

        // Initialize the prediction flag;
        boolean predictionFlag = false;

        // Make a prediction based on if the counter is greater than or equal to the taken prediction
        if (_theCounters[counterIndex] >= _theTakenPrediction)
        {
            // set the prediction flag to true
            predictionFlag = true;
        }

        // Update the counter based on the incoming outcome flag
        if (true == outcome && _theCounters[counterIndex] < _theMax)
        {
            // increment the counter
            _theCounters[counterIndex]++;
        }
        else if (false == outcome && _theCounters[counterIndex] > 0)
        {
            // decrement the counter
            _theCounters[counterIndex]--;
        }

        // Update the number of mispredictions based on comparing the prediction flag and the outcome
        if (predictionFlag != outcome)
        {
            // increment the number of mispredictions
            this._theNumberOfMispredictions++;
        }
    }

    public void printFinalContentToScreen()
    {
        try 
        {
            System.out.println("FINAL BIMODAL CONTENTS");
            for (int counterIndex = 0; counterIndex < _theCounters.length; counterIndex++)
            {
                // print the contents here
                System.out.println( counterIndex + "\t" + _theCounters[counterIndex]);
            }   
        } 
        catch (Exception e) 
        {
            System.out.println("An error occurred while printing the Bimodal Predictor's counter content to the screen, here's the error: ");
			e.printStackTrace();
        }
    }
}