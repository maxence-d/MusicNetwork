package madeutils;

public class MadeException extends RuntimeException{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -1247038151228687364L;
	public MadeException(String s, Object... args)
	{
		super(String.format(s, args));
	}
	public MadeException(String s)
	{
		super(s);
	}
}
