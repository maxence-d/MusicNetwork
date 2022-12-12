package madeutils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

/***
 * 
 * @author     Max
 *
 *             Utility class that binds an Enum E (i.e. columns in a JTable) with a class T. It is possible to map a Getter/Setter for each colum to a getter/setter function in the object. USAGE EXAMPLE SEE SOURCE FILE
 * @param  <T> The class that is displayed in the table
 * @param  <E> The enum representing the columns (i.e. column headers)
 */
/*-
 * USAGE EXAMPLE
 * 
 * 
public class TableModelCsv extends AbstractTableModel {
	static MadeLogger logger = MadeUtils.getLogger();
	List<MoneyTransaction> source;

	enum ColumnIndex {
		Date, Description, Value, Currency, Payee, Category, Memo;
	};

	TableColumn<MoneyTransaction, ColumnIndex> columns = new TableColumn<>(ColumnIndex.values());

	public TableModelCsv() {

		Arrays.stream(ColumnIndex.values()).forEach(val -> {
			switch (val) {
			case Date:
				columns.getValueAtFunc(ColumnIndex.Date, MoneyTransaction::getFormatedDate);
				break;
			case Category:
				columns.getValueAtFunc(ColumnIndex.Category, MoneyTransaction::getCategory);
				columns.setValueAtFunc(ColumnIndex.Category, MoneyTransaction::setCategory);
				break;
			case Currency:
				columns.getValueAtFunc(ColumnIndex.Currency, MoneyTransaction::getCurrency);
				break;
			case Description:
				columns.getValueAtFunc(ColumnIndex.Description, MoneyTransaction::getDescription);
				break;
			case Memo:
				columns.getValueAtFunc(ColumnIndex.Memo, MoneyTransaction::getMemo);
				columns.setValueAtFunc(ColumnIndex.Memo, MoneyTransaction::setMemo);
				break;
			case Payee:
				columns.getValueAtFunc(ColumnIndex.Payee, MoneyTransaction::getPayee);
				columns.setValueAtFunc(ColumnIndex.Payee, MoneyTransaction::setPayee);
				break;
			case Value:
				columns.getValueAtFunc(ColumnIndex.Value, MoneyTransaction::getValue);
				break;
			default:
				break;
			}
		});

		source = Controller.getKernel().getTransactions();
		Controller.getKernel().addPropertyChangeListener(Events.TR_LIST_CHANGED.toString(), new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				fireTableDataChanged();
			}
		});
	}

	@Override
	public int getRowCount() {
		return source.size();
	}

	@Override
	public int getColumnCount() {
		return columns.count();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		if (columnIndex == -1) {
			return source.get(rowIndex);
		} else {
			return columns.getValueAt(source.get(rowIndex), columnIndex);
		}
	}

	public void setsource(List<MoneyTransaction> newTrs) {
		source = newTrs;
	}

	@Override
	public String getColumnName(int column) {
		return columns.getNameOfCol(column);
	}

	@Override
	public Class<?> getColumnClass(int columnIndex) {
		return String.class;
	}

	@Override
	public boolean isCellEditable(int rowIndex, int columnIndex) {
		return columns.hasSetterAt(columnIndex);
	}

	@Override
	public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
		columns.setValueAt(source.get(rowIndex), (String) aValue, columnIndex);
	}

	public MoneyTransaction getTransactionAt(int row) {
		return (MoneyTransaction) getValueAt(row, -1);
	}
}


 */
public class TableColumn<T, E extends Enum<E>> {

	private List<E> columns = new ArrayList<>();
	private Map<E, Function<T, Object>> getValueAt = new HashMap<>();
	private Map<E, BiFunction<T, String, Object>> setValueAt = new HashMap<>();

	/**
	 * The Enum.values() must be passed as parameter. The columns index as integer will be the same as the order in the enum.
	 * 
	 * @param values
	 */
	public TableColumn(E[] values) {
		Arrays.stream(values).forEach(value -> {
			columns.add(value);
		});
	}

	/**
	 * Returns the enum corresponding to the column index
	 * 
	 * @param  col
	 * @return
	 */
	public E getEnumOfCol(int col) {
		assert col < columns.size();
		return columns.get(col);
	}

	/**
	 * Returns the name of the column at the given index
	 * 
	 * @param  col
	 * @return
	 */
	public String getNameOfCol(int col) {
		assert col < columns.size();
		return columns.get(col).toString();
	}

	/**
	 * Use to set the getter value (called on valueAt) for the given column
	 * 
	 * @param value
	 * @param func
	 */
	public void getValueAtFunc(E value, Function<T, Object> func) {
		getValueAt.put(value, func);
	}

	/**
	 * Use to set the setter value (called on setValueAt) for the given column. Optional
	 * 
	 * @param value
	 * @param func
	 */
	public void setValueAtFunc(E value, BiFunction<T, String, Object> func) {
		setValueAt.put(value, func);
	}

	/**
	 * Call in JTableModel:valueAt to call the getter in the underlyiong object at the given row.
	 * 
	 * @param  src
	 * @param  col
	 * @return
	 */
	public Object getValueAt(T src, int col) {
		assert col < columns.size();
		E value = columns.get(col);
		if (getValueAt.containsKey(value))
			return getValueAt.get(value).apply(src);
		else
			return new Object();
	}

	/**
	 * Call in JTableModel:valueAt to call the setter in the underlyiong object at the given row.
	 * 
	 * @param  src
	 * @param  col
	 * @return
	 */
	public void setValueAt(T src, String param, int col) {
		assert col < columns.size();
		E value = columns.get(col);
		if (setValueAt.containsKey(value))
			setValueAt.get(value).apply(src, param);
	}

	/**
	 * returns the number of columns i.e. number of enums
	 * 
	 * @return
	 */
	public int count() {
		return columns.size();
	}

	public boolean hasSetterAt(int col) {
		assert col < columns.size();
		return setValueAt.containsKey(getEnumOfCol(col));
	}
}
