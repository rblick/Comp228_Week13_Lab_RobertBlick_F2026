package application;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RandomNos 
{
	public static List<Integer> generateLottoNumbers(int count, int min, int max) 
	{
		SecureRandom secureRandom = new SecureRandom();
		
		List<Integer> availableNumbers = new ArrayList<>();
		
		for (int i = min; i <= max; i++) 
		{
		    availableNumbers.add(i);
		}
		
		Collections.shuffle(availableNumbers, secureRandom);
		
		List<Integer> selectedNumbers = new ArrayList<>();
		
		for (int i = 0; i < count; i++) 
		{
		    selectedNumbers.add(availableNumbers.get(i));
		}
		
		Collections.sort(selectedNumbers);
		
		return selectedNumbers;
	}
}
