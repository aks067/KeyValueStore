import java.util.concurrent.ConcurrentHashMap;

class KVStore {
    private ConcurrentHashMap<String, String> map;

    public KVStore() {
        map = new ConcurrentHashMap<String, String>();
    }

    public void storeValue(String key, String value) {
        map.put(key, value);
        System.out.println("Value Stored!");
    }

    public String getValue(String key) {
        return map.get(key);
    }

    public void deleteValue(String key) {
        map.remove(key);
        System.out.println("Value Deleted!");
    }
}