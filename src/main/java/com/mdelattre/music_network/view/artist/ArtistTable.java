package com.mdelattre.music_network.view.artist;

import static com.mdelattre.music_network.controller.ControllerEvents.*;
import static com.mdelattre.music_network.view.GuiEvents.*;

import java.awt.Desktop;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ProgressMonitor;
import javax.swing.RowFilter;
import javax.swing.SwingWorker;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.TableRowSorter;

import org.apache.hc.core5.http.ParseException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.mdelattre.music_network.Main;
import com.mdelattre.music_network.controller.Event;
import com.mdelattre.music_network.controller.Pcs;
import com.mdelattre.music_network.legacy.LegacyEvents;
import com.mdelattre.music_network.model.Artist;
import com.mdelattre.music_network.view.GuiEvents;

import madeutils.MadeLogger;
import madeutils.MadeUtils;
import se.michaelthelin.spotify.exceptions.SpotifyWebApiException;

public class ArtistTable extends JTable implements PropertyChangeListener {

	MadeLogger logger = MadeUtils.getLogger();
	private ArtistsViewModel artistTableModel;
	private PropertyChangeSupport pcs = Pcs.pcs();
	private boolean hideUnknown;
	private boolean hideComplete;
	private boolean followedOnly;


	public ArtistTable() {
		artistTableModel = new ArtistsViewModel();

		getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_INTERVAL_SELECTION);
		getSelectionModel().addListSelectionListener(new ListSelectionListener() {
			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (!e.getValueIsAdjusting()) {
					pcs.firePropertyChange(ARTISTS_SELECTED, null, getSelected());
				}
				return;
			}
		});
		setModel(artistTableModel);
		setAutoCreateRowSorter(true);
		setFillsViewportHeight(true);
		getTableHeader().setReorderingAllowed(false);

		final JPopupMenu popupMenu = new ArtistPopupMenu(this);

		setComponentPopupMenu(popupMenu);

		setFilters();
		pcs.addPropertyChangeListener(this);
	}

	public ArtistsViewModel getModel() {
		return artistTableModel;
	}

	public List<Artist> getSelected() {
		List<Artist> artists = Arrays.stream(getSelectedRows()).boxed()
				.map(row -> artistTableModel.getAt(convertRowIndexToModel(row))).toList();
		return artists;
	}
	public List<String> getSelectedIds() {
		return getSelected().stream().map(a -> a.getId()).toList();
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		final String name = evt.getPropertyName();
		switch (name) {
		case CB_ARTIST_HIDE_COMPLETE:
			hideComplete = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
			break;
		case CB_ARTIST_HIDE_UNKNOWN:
			hideUnknown = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
			break;
		case CB_FOLLOWED_ONLY:
			followedOnly = (boolean) evt.getNewValue();
			artistTableModel.fireTableDataChanged();
			break;
		}
	}

	@SuppressWarnings("unchecked")
	private void setFilters() {

		RowFilter<ArtistsViewModel, Integer> completeFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				if (hideComplete == false)
					return true;
				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				return !(artist.getCompletion() == 100);
			}
		};

		RowFilter<ArtistsViewModel, Integer> unknownFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				if (hideUnknown == false)
					return true;
				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				return !artist.isShallow();
			}
		};

		RowFilter<ArtistsViewModel, Integer> followedFilter = new RowFilter<ArtistsViewModel, Integer>() {
			@Override
			public boolean include(Entry<? extends ArtistsViewModel, ? extends Integer> entry) {
				if (followedOnly == false)
					return true;
				Artist artist = entry.getModel().getAt(entry.getIdentifier());
				return artist.isFollowed();
			}
		};
		List<RowFilter<ArtistsViewModel, Integer>> filters = new ArrayList<>();
		filters.add(unknownFilter);
		filters.add(completeFilter);
		filters.add(followedFilter);

		((TableRowSorter<ArtistsViewModel>) getRowSorter()).setRowFilter(RowFilter.andFilter(filters));
	}

}
