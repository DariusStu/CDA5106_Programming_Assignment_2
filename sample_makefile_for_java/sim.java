import java.io.File;
import java.util.Scanner;

class sim {
	public static void main(String[] commandLineArguments) 
	{
		/**
		 * This project was done by Darius Stuvaints for CDA 5106 Spring 2022 Semester
		 * The definitions for the variable names were taken from the MP2_Instructions.pdf 
		 * Get the command line arguments, and the format for running the simulator is below:
		 *     - java sim smith <B> <tracefile.txt>: This will simulate a smith n-bit counter predictor,
		 *       ○ B is the number of counter bits used for prediction. 
		 *     
		 *     - java sim bimodal <M2> <tracefile.txt>: This will simulate a bimodal predictor
		 *       ○ M2 is the number of PC bits used to index the bimodal table.
		 * 
		 *     - java sim gshare <M1> <N> <tracefile.txt>: This will simulate a gshare predictor
		 *       ○ M1 and N are the number of PC bits & global branch history register bits used to 
		 *         index the gshare table, respectively.
		 * 
		 *     - java sim hybrid <K> <M1> <N> <M2> <tracefile.txt>: This will simulate a hybrid predictor.
		 *       ○ K is the number of PC bits used to index the chooser table.
		 *       ○ M1 & N are the number of PC bits and global branch history register bits used to index
		 *         the gshare table (respectively).
		 *       ○ M2 is the number of PC bits used to index the bimodal table.
		 */

		 // Read input file & print to the screen 
		 try 
		 {
			IPredictor branch_predictor;
			String file_path = "../traces/";
			File trace_file;
			
			// Switch on the input
			switch (commandLineArguments[0])
			{
				case "smith": // smith-predictor
				{
					branch_predictor = new SmithPredictor(Integer.parseInt(commandLineArguments[1]));
					trace_file = new File(file_path + commandLineArguments[2]);
					break;
				}
				case "bimodal": // bimodal-predictor
				{
					branch_predictor = new BimodalPredictor(Integer.parseInt(commandLineArguments[1]));
					trace_file = new File(file_path + commandLineArguments[2]);
					break;
				}
				case "gshare": // gshare-predictor
				{
					branch_predictor = new GsharePredictor(Integer.parseInt(commandLineArguments[1]), Integer.parseInt(commandLineArguments[2]));
					trace_file = new File(file_path + commandLineArguments[3]);
					break;
				}
				case "hybrid": // hybrid-predictor
				{
					branch_predictor = new HybridPredictor(Integer.parseInt(commandLineArguments[1]), Integer.parseInt(commandLineArguments[2]), 
															Integer.parseInt(commandLineArguments[3]), Integer.parseInt(commandLineArguments[4]));
					trace_file = new File(file_path + commandLineArguments[5]);
					break;
				}
				default: // unsupported-predictor
				{
					// set to NULL just to cover the default case 
					branch_predictor = null;
					trace_file = null;
					System.out.println("Unsupported predictor provided: " + commandLineArguments[0]);
					return;
				}
			}
			// scan the file 
			Scanner scan = new Scanner(trace_file);
			while (scan.hasNextLine())
			{
				String instruction = scan.nextLine();
				String[] command = instruction.split(" ");
				
				// Check if we must "take" the branch
				if (command[1].equals("t"))
				{
					branch_predictor.predict(command[0], true);
				}
				else // do NOT take branch
				{
					branch_predictor.predict(command[0], false);
				}
			}

			// close scanner 
			scan.close();

			// format the misprediction rate into a percentage
			double misprediction_rate = Utility.formatMispredictionRate(branch_predictor.getTheNumberOfMispredictions(), branch_predictor.getTheNumberOfPredictions());

			System.out.println("This project was done by Darius Stuvaints for CDA-5106");
			System.out.println("COMMAND");
			
			// Note this is met to match the validation files but to actually execute this simulator you MUST run java sim 
			System.out.print("java sim ");
			for (String argument : commandLineArguments)
			{
				// Print the command line arguments to the screen as well
				System.out.print(argument + " "); 
			}
			System.out.println("\nOUTPUT");
			System.out.println("number of predictions:\t\t" + branch_predictor.getTheNumberOfPredictions());
			System.out.println("number of mispredictions:\t" + branch_predictor.getTheNumberOfMispredictions());
			System.out.println("misprediction rate:\t\t" + String.format("%.2f", misprediction_rate) + "%");
			branch_predictor.printFinalContentToScreen();
		} 
		 catch (Exception e) 
		{
			System.out.println("An error occurred while reading the input trace file or printing simulation results to the screen, here's the error: ");
			e.printStackTrace();
		}
	}
}
