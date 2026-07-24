package mx.kenzie.grail.structure;

public interface Mapping<Key, Value> {

    Value get(Key key);

}
