package com.deskmedia.utils;

public class NumberUtils {

	public static int unableNegative(int num){

		if(num < 0){
			return 0;
		}
		return num;
	}
}
