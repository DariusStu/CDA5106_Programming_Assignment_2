import java.lang.Math;

/**
 * This class represents a gshare branch predictor. This class inherits from IPredictor
 */
public class GsharePredictor extends IPredictor
{
    // The number of PC bits used to index the gshare table.
    int m;

    // The global branch history register bits used to index the gshare table
    int n;

    // Global history Register
    int _theGHR;
    int[] _theCounters;

    public GsharePredictor(int incoming_pc_bits, int incoming_gbhr_bits)
    {
        // Initialize variables
        this.m = incoming_pc_bits;
        this.n = incoming_gbhr_bits;
        this._theNumberOfPredictions = 0;
        this._theNumberOfMispredictions = 0;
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
        Long value = Long.decode("0x" + program_counter);

        // get the lower most m bits
        int mBits = (int) (value / 4) % _theCounters.length;

        // get the m-n MSB bits (MSB indicates branch prediction)
        int m_n_Bits = (int) (mBits / Math.pow(2,n));

        // get n LSB of the program counter 
        int nBits = (int) (value / 4) % ((int) Math.pow(2,n));

        /**
         * The current n-bit global brnch history register is XORed with the lowermost n bits of the indec (PC) bits.
         * Where PC is program counter, so compute the XOR.
         */

        int xor = nBits ^ _theGHR;

        // compute the counter index and shift the bits to the left
        int counterIndex = m_n_Bits << n;
        counterIndex = counterIndex + xor;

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

        // Update the Global History Register
        _theGHR = _theGHR >> 1;

        /**
         * if the outcome was TRUE, insert 1 as MSB (branch prediction) to the GHR,
         * else doing nothing is adding 0 to the GHR
         */
        if (outcome)
        {
            _theGHR = _theGHR + (int) Math.pow(2, n-1);
        }

    }

    public void printFinalContentToScreen()
    {
        try 
        {
            System.out.println("FINAL GSHARE CONTENTS");
            for (int counterIndex = 0; counterIndex < _theCounters.length; counterIndex++)
            {
                // print the contents here
                System.out.println( counterIndex + "\t" + _theCounters[counterIndex]);
            }   
        } 
        catch (Exception e) 
        {
            System.out.println("An error occurred while printing the Gshare Predictor's counter content to the screen, here's the error: ");
			e.printStackTrace();
        }
    }
}