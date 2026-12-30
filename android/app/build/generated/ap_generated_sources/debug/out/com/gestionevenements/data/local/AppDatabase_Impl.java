package com.gestionevenements.data.local;

import androidx.annotation.NonNull;
import androidx.room.InvalidationTracker;
import androidx.room.RoomOpenDelegate;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.SQLite;
import androidx.sqlite.SQLiteConnection;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile EvenementDao _evenementDao;

  @Override
  @NonNull
  protected RoomOpenDelegate createOpenDelegate() {
    final RoomOpenDelegate _openDelegate = new RoomOpenDelegate(3, "693910159719d01aae96c153937d4a5f", "e2f61b7d41ce410fe06d2dd54cf655f2") {
      @Override
      public void createAllTables(@NonNull final SQLiteConnection connection) {
        SQLite.execSQL(connection, "CREATE TABLE IF NOT EXISTS `evenements` (`id` INTEGER NOT NULL, `titre` TEXT, `lieu` TEXT, `dateDebut` TEXT, `imageUrl` TEXT, `dateFin` TEXT, `capacite` INTEGER NOT NULL, `placesRestantes` INTEGER NOT NULL, `categorieId` INTEGER NOT NULL, `categorieNom` TEXT, `ville` TEXT, `inscrit` INTEGER NOT NULL, `favori` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        SQLite.execSQL(connection, "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        SQLite.execSQL(connection, "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '693910159719d01aae96c153937d4a5f')");
      }

      @Override
      public void dropAllTables(@NonNull final SQLiteConnection connection) {
        SQLite.execSQL(connection, "DROP TABLE IF EXISTS `evenements`");
      }

      @Override
      public void onCreate(@NonNull final SQLiteConnection connection) {
      }

      @Override
      public void onOpen(@NonNull final SQLiteConnection connection) {
        internalInitInvalidationTracker(connection);
      }

      @Override
      public void onPreMigrate(@NonNull final SQLiteConnection connection) {
        DBUtil.dropFtsSyncTriggers(connection);
      }

      @Override
      public void onPostMigrate(@NonNull final SQLiteConnection connection) {
      }

      @Override
      @NonNull
      public RoomOpenDelegate.ValidationResult onValidateSchema(
          @NonNull final SQLiteConnection connection) {
        final Map<String, TableInfo.Column> _columnsEvenements = new HashMap<String, TableInfo.Column>(13);
        _columnsEvenements.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("titre", new TableInfo.Column("titre", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("lieu", new TableInfo.Column("lieu", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("dateDebut", new TableInfo.Column("dateDebut", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("imageUrl", new TableInfo.Column("imageUrl", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("dateFin", new TableInfo.Column("dateFin", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("capacite", new TableInfo.Column("capacite", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("placesRestantes", new TableInfo.Column("placesRestantes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("categorieId", new TableInfo.Column("categorieId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("categorieNom", new TableInfo.Column("categorieNom", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("ville", new TableInfo.Column("ville", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("inscrit", new TableInfo.Column("inscrit", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsEvenements.put("favori", new TableInfo.Column("favori", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final Set<TableInfo.ForeignKey> _foreignKeysEvenements = new HashSet<TableInfo.ForeignKey>(0);
        final Set<TableInfo.Index> _indicesEvenements = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoEvenements = new TableInfo("evenements", _columnsEvenements, _foreignKeysEvenements, _indicesEvenements);
        final TableInfo _existingEvenements = TableInfo.read(connection, "evenements");
        if (!_infoEvenements.equals(_existingEvenements)) {
          return new RoomOpenDelegate.ValidationResult(false, "evenements(com.gestionevenements.data.local.EvenementEntity).\n"
                  + " Expected:\n" + _infoEvenements + "\n"
                  + " Found:\n" + _existingEvenements);
        }
        return new RoomOpenDelegate.ValidationResult(true, null);
      }
    };
    return _openDelegate;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final Map<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final Map<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "evenements");
  }

  @Override
  public void clearAllTables() {
    super.performClear(false, "evenements");
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final Map<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(EvenementDao.class, EvenementDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final Set<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public EvenementDao evenementDao() {
    if (_evenementDao != null) {
      return _evenementDao;
    } else {
      synchronized(this) {
        if(_evenementDao == null) {
          _evenementDao = new EvenementDao_Impl(this);
        }
        return _evenementDao;
      }
    }
  }
}
