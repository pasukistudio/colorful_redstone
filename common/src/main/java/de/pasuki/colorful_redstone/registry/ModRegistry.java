package de.pasuki.colorful_redstone.registry;

import de.pasuki.colorful_redstone.ColorfulRedstone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

/** Content of one registry, declared in common code and registered by each loader. */
public final class ModRegistry<T> implements Iterable<ModRegistry.Entry<T>> {
    private final List<Entry<T>> entries = new ArrayList<>();

    public Entry<T> register(String name, Supplier<? extends T> factory) {
        Entry<T> entry = new Entry<>(name, factory);
        entries.add(entry);
        return entry;
    }

    /** Hands every entry to the loader in declaration order. */
    public void registerAll(BiConsumer<String, Supplier<T>> sink) {
        entries.forEach(entry -> sink.accept(entry.name, entry::create));
    }

    @Override
    public Iterator<Entry<T>> iterator() {
        return Collections.unmodifiableList(entries).iterator();
    }

    public static final class Entry<T> implements Supplier<T> {
        private final String name;
        private final Supplier<? extends T> factory;
        private T value;

        private Entry(String name, Supplier<? extends T> factory) {
            this.name = name;
            this.factory = factory;
        }

        private T create() {
            value = factory.get();
            return value;
        }

        @Override
        public T get() {
            if (value == null) {
                throw new IllegalStateException(ColorfulRedstone.MOD_ID + ":" + name + " is not registered yet");
            }
            return value;
        }
    }
}
