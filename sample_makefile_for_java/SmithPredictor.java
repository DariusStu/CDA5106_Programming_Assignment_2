/**
 * This class represents a smith n-bit counter predictor. This class inherits from IPredictor
 */
public class SmithPredictor extends IPredictor
{
    int _theBits;
    int _theCounter;

    public SmithPredictor(int incoming_bits)
    {
        // Initialize the member variables
        this._theBits = incoming_bits;
        this._theCounter = this._theTakenPrediction = Utility.computeTheCounter(incoming_bits);
        this._theMax = Utility.computeTheMaxCounter(incoming_bits);
        this._theNumberOfPredictions = 0;
        this._theNumberOfMispredictions = 0;
    }

    public void predict(String program_counter, boolean outcome)
    {
        // Increment the number of predictions
        this._theNumberOfPredictions++;

        // Initialize the prediction flag;
        boolean predictionFlag = false;

        // Make a prediction based on if the counter is greater than or equal to the taken prediction
        if (_theCounter >= _theTakenPrediction)
        {
            // set the prediction flag to true
            predictionFlag = true; 
        }

        // Update the counter based on the incoming outcome flag
        if (true == outcome && _theCounter < _theMax)
        {
            // increment the counter
            _theCounter++;
        }
        else if (false == outcome && _theCounter > 0)
        {
            // decrement the counter
            _theCounter--;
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
            System.out.println("FINAL COUNTER CONTENT:\t\t" + _theCounter);    
        } 
        catch (Exception e) 
        {
            System.out.println("An error occurred while printing the Smith Predictor's counter content to the screen, here's the error: ");
			e.printStackTrace();
        }
    }
}