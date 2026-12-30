package com.gestionevenements.data.local;

import androidx.annotation.NonNull;
import androidx.room.EntityInsertAdapter;
import androidx.room.RoomDatabase;
import androidx.room.util.DBUtil;
import androidx.room.util.SQLiteStatementUtil;
import androidx.sqlite.SQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;
import kotlin.Unit;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation", "removal"})
public final class EvenementDao_Impl extends EvenementDao {
  private final RoomDatabase __db;

  private final EntityInsertAdapter<EvenementEntity> __insertAdapterOfEvenementEntity;

  public EvenementDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertAdapterOfEvenementEntity = new EntityInsertAdapter<EvenementEntity>() {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `evenements` (`id`,`titre`,`lieu`,`dateDebut`,`imageUrl`,`dateFin`,`capacite`,`placesRestantes`,`categorieId`,`categorieNom`,`ville`,`inscrit`,`favori`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SQLiteStatement statement, final EvenementEntity entity) {
        statement.bindLong(1, entity.id);
        if (entity.titre == null) {
          statement.bindNull(2);
        } else {
          statement.bindText(2, entity.titre);
        }
        if (entity.lieu == null) {
          statement.bindNull(3);
        } else {
          statement.bindText(3, entity.lieu);
        }
        if (entity.dateDebut == null) {
          statement.bindNull(4);
        } else {
          statement.bindText(4, entity.dateDebut);
        }
        if (entity.imageUrl == null) {
          statement.bindNull(5);
        } else {
          statement.bindText(5, entity.imageUrl);
        }
        if (entity.dateFin == null) {
          statement.bindNull(6);
        } else {
          statement.bindText(6, entity.dateFin);
        }
        statement.bindLong(7, entity.capacite);
        statement.bindLong(8, entity.placesRestantes);
        statement.bindLong(9, entity.categorieId);
        if (entity.categorieNom == null) {
          statement.bindNull(10);
        } else {
          statement.bindText(10, entity.categorieNom);
        }
        if (entity.ville == null) {
          statement.bindNull(11);
        } else {
          statement.bindText(11, entity.ville);
        }
        final int _tmp = entity.inscrit ? 1 : 0;
        statement.bindLong(12, _tmp);
        final int _tmp_1 = entity.favori ? 1 : 0;
        statement.bindLong(13, _tmp_1);
      }
    };
  }

  @Override
  public void inserer(final List<EvenementEntity> evenements) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      __insertAdapterOfEvenementEntity.insert(_connection, evenements);
      return null;
    });
  }

  @Override
  public void remplacer(final List<EvenementEntity> evenements) {
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      EvenementDao_Impl.super.remplacer(evenements);
      return Unit.INSTANCE;
    });
  }

  @Override
  public List<EvenementEntity> lister() {
    final String _sql = "SELECT * FROM evenements ORDER BY dateDebut";
    return DBUtil.performBlocking(__db, true, false, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        final int _columnIndexOfId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "id");
        final int _columnIndexOfTitre = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "titre");
        final int _columnIndexOfLieu = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "lieu");
        final int _columnIndexOfDateDebut = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "dateDebut");
        final int _columnIndexOfImageUrl = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "imageUrl");
        final int _columnIndexOfDateFin = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "dateFin");
        final int _columnIndexOfCapacite = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "capacite");
        final int _columnIndexOfPlacesRestantes = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "placesRestantes");
        final int _columnIndexOfCategorieId = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "categorieId");
        final int _columnIndexOfCategorieNom = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "categorieNom");
        final int _columnIndexOfVille = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "ville");
        final int _columnIndexOfInscrit = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "inscrit");
        final int _columnIndexOfFavori = SQLiteStatementUtil.getColumnIndexOrThrow(_stmt, "favori");
        final List<EvenementEntity> _result = new ArrayList<EvenementEntity>();
        while (_stmt.step()) {
          final EvenementEntity _item;
          _item = new EvenementEntity();
          _item.id = _stmt.getLong(_columnIndexOfId);
          if (_stmt.isNull(_columnIndexOfTitre)) {
            _item.titre = null;
          } else {
            _item.titre = _stmt.getText(_columnIndexOfTitre);
          }
          if (_stmt.isNull(_columnIndexOfLieu)) {
            _item.lieu = null;
          } else {
            _item.lieu = _stmt.getText(_columnIndexOfLieu);
          }
          if (_stmt.isNull(_columnIndexOfDateDebut)) {
            _item.dateDebut = null;
          } else {
            _item.dateDebut = _stmt.getText(_columnIndexOfDateDebut);
          }
          if (_stmt.isNull(_columnIndexOfImageUrl)) {
            _item.imageUrl = null;
          } else {
            _item.imageUrl = _stmt.getText(_columnIndexOfImageUrl);
          }
          if (_stmt.isNull(_columnIndexOfDateFin)) {
            _item.dateFin = null;
          } else {
            _item.dateFin = _stmt.getText(_columnIndexOfDateFin);
          }
          _item.capacite = (int) (_stmt.getLong(_columnIndexOfCapacite));
          _item.placesRestantes = _stmt.getLong(_columnIndexOfPlacesRestantes);
          _item.categorieId = _stmt.getLong(_columnIndexOfCategorieId);
          if (_stmt.isNull(_columnIndexOfCategorieNom)) {
            _item.categorieNom = null;
          } else {
            _item.categorieNom = _stmt.getText(_columnIndexOfCategorieNom);
          }
          if (_stmt.isNull(_columnIndexOfVille)) {
            _item.ville = null;
          } else {
            _item.ville = _stmt.getText(_columnIndexOfVille);
          }
          final int _tmp;
          _tmp = (int) (_stmt.getLong(_columnIndexOfInscrit));
          _item.inscrit = _tmp != 0;
          final int _tmp_1;
          _tmp_1 = (int) (_stmt.getLong(_columnIndexOfFavori));
          _item.favori = _tmp_1 != 0;
          _result.add(_item);
        }
        return _result;
      } finally {
        _stmt.close();
      }
    });
  }

  @Override
  public void vider() {
    final String _sql = "DELETE FROM evenements";
    DBUtil.performBlocking(__db, false, true, (_connection) -> {
      final SQLiteStatement _stmt = _connection.prepare(_sql);
      try {
        _stmt.step();
        return null;
      } finally {
        _stmt.close();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
