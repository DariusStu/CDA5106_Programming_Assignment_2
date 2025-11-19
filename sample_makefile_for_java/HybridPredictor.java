import java.lang.Math;

/**
 * This class represents a hybrid branch predictor. This class inherits from IPredictor
 */
public class HybridPredictor extends IPredictor
{
    int k;
    int m1;
    int n;
    int m2;
    int[] _theBimodalPredictors;
    int[] _theGSharePredictors;
    int[] _theChooser;
    long _theGHR;
    int _theNumberOfBimodalMispredictions;
    int _theNumberOfGShareMispredictions;

    public HybridPredictor(int incoming_k, int incoming_m_for_gshare, int incoming_n_for_gshare, int incoming_m_for_bimodal)
    {
        // Initialize member variables
        this.k = incoming_k;
        this.m1 = incoming_m_for_gshare;
        this.n = incoming_n_for_gshare;
        this.m2 = incoming_m_for_bimodal;
        this._theNumberOfPredictions = 0;
        this._theNumberOfMispredictions = 0;
        this._theNumberOfBimodalMispredictions = 0;
        this._theNumberOfGShareMispredictions = 0;
        
        // Note: the max number the counter can reach is 7
        this._theMax = 7;

        /**
         * This was take from the instruction pdf we were given. 
         * If the counter value is greater than or equal to 4, then the branch is predicted taken, 
         * else it is predicted not-taken.
         */ 
        this._theTakenPrediction = 4;

        // the size of the bimodal pridictors array is 2 ^ m2
        int bimodalArraySize = 1 << m2;
        this._theBimodalPredictors = new int[bimodalArraySize];
        for (int bimodalIndex = 0; bimodalIndex < _theBimodalPredictors.length; bimodalIndex++)
        {
            // All entries initialized to 4
            _theBimodalPredictors[bimodalIndex] = 4;
        }

        // the size of the gshare predictors array is 2 ^ m1;
        int gshareArraySize = 1 << m1;
        this._theGSharePredictors = new int[gshareArraySize];
        for (int gshareIndex = 0; gshareIndex < _theGSharePredictors.length; gshareIndex++)
        {
            // All entries initialized to 4
            _theGSharePredictors[gshareIndex] = 4;
        }

        // the size of the chooser array is 2 ^ k
        int chooserArraySize = 1 << k;
        this._theChooser = new int[chooserArraySize];
        for (int chooserIndex = 0; chooserIndex < _theChooser.length; chooserIndex++)
        {
            // All entries initialized to 1
            _theChooser[chooserIndex] = 1;
        }
    }

    public void predict(String program_counter, boolean outcome)
    {
        // Increment the number of predictions
        this._theNumberOfPredictions++;
        boolean bimodalPredictionFlag = false;
        boolean gsharePredictionFlag = false;
        long branchActualOutcomeHistoryBit = 0;
        boolean bimodalCorrectFlag = false;
        boolean gshareCorrectFlag = false;
        Long value = Long.decode("0x" + program_counter);

        // mask used to get m2 bits, which is equal 2 ^ m2 - 1
        int mask_M2 = (1 << m2) - 1;

        // mask used to get n bits, which is equal to 2 ^ n -1
        long mask_N = (1 << n) - 1;

        // mask used to get m1_n bits after n bits
        long mask_M_N = ((1 << (m1 - n)) - 1) << n;

        // mask used get k bits, which is equal to 2 ^ k - 1
        long mask_K = (1 << k) - 1;

        // compute the bimodalIndex
        int bimodalIndex = (int) ((value >> 2) & mask_M2);
        if (_theBimodalPredictors[bimodalIndex] >= _theTakenPrediction)
        {
            // predict to take
            bimodalPredictionFlag = true;
        }
        else
        {
            // predict to not take
            bimodalPredictionFlag = false;
        }

        // compute the gshareIndex
        int gshareIndex = (int) ((((value >> 2) & mask_N) ^ _theGHR) | ((value >> 2) & mask_M_N));
        if (_theGSharePredictors[gshareIndex] >= _theTakenPrediction)
        {
            // predict to take 
            gsharePredictionFlag = true;
        }
        else 
        {
            // predict to not take
            gsharePredictionFlag = false;
        }

        int chooserIndex = (int)((value >> 2) & mask_K);

        // Use either bimodal or gshare prediction based on chooser value at chooser index location in the array.
        if (_theChooser[chooserIndex] < 2) 
        {
            // bimodal bredictor is selected
            if (true == outcome)
            {
                branchActualOutcomeHistoryBit = 1;
                if (_theBimodalPredictors[bimodalIndex] < _theMax)
                {
                    // increment
                    _theBimodalPredictors[bimodalIndex]++;
                }
            }
            else if (false == outcome)
            {
                branchActualOutcomeHistoryBit = 0;
                if (_theBimodalPredictors[bimodalIndex] > 0)
                {
                    // decrement
                    _theBimodalPredictors[bimodalIndex]--;
                }
            }

            if (bimodalPredictionFlag != outcome)
            {
                // increment the number of mispredictions
                this._theNumberOfBimodalMispredictions++;
            }
        }
        else
        {
            // gshare predictor is selected
            if (true == outcome)
            {
                branchActualOutcomeHistoryBit = 1;
                if (_theGSharePredictors[gshareIndex] < _theMax)
                {
                    // increment
                    _theGSharePredictors[gshareIndex]++;
                }
            }
            else if (false == outcome)
            {
                branchActualOutcomeHistoryBit = 0;
                if (_theGSharePredictors[gshareIndex] > 0)
                {
                    // decrement
                    _theGSharePredictors[gshareIndex]--;                    
                }
            }
            if (gsharePredictionFlag != outcome)
            {
                // increment the number of mispredictions
                this._theNumberOfGShareMispredictions++;
            }
        }

        // Update the Global History Register
        _theGHR = (_theGHR >> 1) | (branchActualOutcomeHistoryBit << (n -1));

        if (bimodalPredictionFlag == outcome)
        {
            bimodalCorrectFlag = true;
        }
        else
        {
            bimodalCorrectFlag = false;
        }

        if (gsharePredictionFlag == outcome)
        {
            gshareCorrectFlag = true;
        }
        else
        {
            gshareCorrectFlag = false;
        }

        // Update the chooser array based on bimodal and gshare branch predictions
        if (gshareCorrectFlag && !bimodalCorrectFlag)
        {
            // check chooser index
            if (_theChooser[chooserIndex] < 3)
            {
                // increment
                _theChooser[chooserIndex]++;
            }
        }
        else if (!gshareCorrectFlag && bimodalCorrectFlag)
        {
            // check chooser index
            if (_theChooser[chooserIndex] > 0)
            {
                // decrement
                _theChooser[chooserIndex]--;
            }
        }

        _theNumberOfMispredictions = _theNumberOfBimodalMispredictions + _theNumberOfGShareMispredictions;
    }

    public void printFinalContentToScreen()
    {
        try 
        {
            System.out.println("FINAL CHOOSER CONTENTS");
            for (int chooserIndex = 0; chooserIndex < _theChooser.length; chooserIndex++)
            {
                // print the contents here
                System.out.println(chooserIndex + "\t" + _theChooser[chooserIndex]);
            }

            System.out.println("FINAL GSHARE CONTENTS");
            for (int gshareIndex = 0; gshareIndex < _theGSharePredictors.length; gshareIndex++)
            {
                // print the contents here
                System.out.println(gshareIndex + "\t" + _theGSharePredictors[gshareIndex]);
            }

            System.out.println("FINAL BIMODAL CONTENTS");
            for (int bimodalIndex = 0; bimodalIndex < _theBimodalPredictors.length; bimodalIndex++)
            {
                // print the contents here
                System.out.println(bimodalIndex + "\t" + _theBimodalPredictors[bimodalIndex]);
            }
        } 
        catch (Exception e) 
        {
            System.out.println("An error occurred while printing the Hybrid Predictor's counter content to the screen, here's the error: ");
			e.printStackTrace();
        }
    }
}