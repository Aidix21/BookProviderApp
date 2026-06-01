package com.example.bookproviderapp;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

public class BookProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.bookproviderapp.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/books");

    private static final int BOOKS = 1;
    private static final int BOOK_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        uriMatcher.addURI(AUTHORITY, "books", BOOKS);
        uriMatcher.addURI(AUTHORITY, "books/#", BOOK_ID);
    }

    private DBHelper dbHelper;
    private SQLiteDatabase db;

    @Override
    public boolean onCreate() {
        dbHelper = new DBHelper(getContext());
        db = dbHelper.getWritableDatabase();
        return (db != null);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        Cursor cursor;
        switch (uriMatcher.match(uri)) {
            case BOOKS:
                cursor = db.query(DBHelper.TABLE_BOOKS, projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case BOOK_ID:
                String id = uri.getLastPathSegment();
                cursor = db.query(DBHelper.TABLE_BOOKS, projection, DBHelper.COLUMN_ID + "=?", new String[]{id}, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
        cursor.setNotificationUri(getContext().getContentResolver(), uri);
        return cursor;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        long rowID = db.insert(DBHelper.TABLE_BOOKS, "", values);
        Uri resultUri = ContentUris.withAppendedId(CONTENT_URI, rowID);
        getContext().getContentResolver().notifyChange(resultUri, null);
        return resultUri;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        int count = db.delete(DBHelper.TABLE_BOOKS, selection, selectionArgs);
        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        int count = db.update(DBHelper.TABLE_BOOKS, values, selection, selectionArgs);
        getContext().getContentResolver().notifyChange(uri, null);
        return count;
    }

    @Override
    public String getType(Uri uri) {
        switch (uriMatcher.match(uri)) {
            case BOOKS:
                return "vnd.android.cursor.dir/vnd.example.books";
            case BOOK_ID:
                return "vnd.android.cursor.item/vnd.example.books";
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }
}