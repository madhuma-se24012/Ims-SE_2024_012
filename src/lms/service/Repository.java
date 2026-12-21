package lms.service;

import java.util.*;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

public class Repository<T>
{
        private final LinkedHashMap<String, T> data = new LinkedHashMap<>();

        private final Function<T, String> idExtractor;

        public Repository(Function<T, String> idExtractor)
        {
            this.idExtractor = idExtractor;
        }


        public void add(T item)
        {
            if (item == null)
            {
                throw new IllegalArgumentException("Item cannot be null");
            }

            String id = idExtractor.apply(item);

            if (data.containsKey(id))
            {
                throw new IllegalArgumentException("ID already exists: " + id);
            }

            data.put(id, item);
        }


        public Optional<T> findById(String id)
        {
            return Optional.ofNullable(data.get(id));
        }

        public boolean exists(String id)
        {
            return data.containsKey(id);
        }

        public List<T> findAll()
        {
            return new ArrayList<>(data.values());
        }

        public List<T> search(Predicate<T> condition)
        {
            return data.values()
                    .stream()
                    .filter(condition)
                    .collect(Collectors.toList());
        }

        public int size()
        {
            return data.size();
        }
 }
