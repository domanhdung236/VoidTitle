public void craftSecretTitle(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;
        int shards = d.getShards();
        if (shards < 50) {
            p.sendMessage(colorHex(PREFIX + "&cBạn cần 50 Mảnh Cổ Ngữ (hiện có: &e" + shards + "&c)."));
            return;
        }

        d.setShards(shards - 50);
        unlockInternal(p, "runeforged", false);
        equip(p, "runeforged");
    }

    public void checkQuests(Player p) {
        if (p == null) return;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return;

        boolean changed = false;
        for (TitleMeta meta : CATALOG) {
            if (meetsRequirement(d, meta.id())) {
                if (unlockInternal(p, meta.id(), false)) {
                    changed = true;
                }
            }
        }
        if (changed) {
            saveDataSafe(p, d, false);
        }
    }

    public int getOwnedCount(Player p) {
        if (p == null) return 0;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null) return 0;
        Set<String> unique = new HashSet<>();
        Collection<String> owned = getOwnedCollection(d);
        if (owned != null) {
            for (String s : owned) {
                if (s != null && !s.isEmpty()) unique.add(normalizeId(s));
            }
        }
        Map<String, Integer> starsMap = d.getStars();
        if (starsMap != null) {
            for (String k : starsMap.keySet()) {
                if (k != null && !k.isEmpty()) unique.add(normalizeId(k));
            }
        }
        return unique.size();
    }

    private int getStarFor(PlayerData d, String titleId) {
        if (d == null || titleId == null) return 0;
        Map<String, Integer> map = d.getStars();
        if (map == null) return 0;
        Integer val = map.get(titleId);
        if (val == null) val = map.get(normalizeId(titleId));
        return val == null ? 0 : Math.max(0, val);
    }

    @SuppressWarnings("unchecked")
    private Collection<String> getOwnedCollection(PlayerData d) {
        if (d == null) return null;
        if (!ownedFieldResolved) {
            for (Field f : d.getClass().getDeclaredFields()) {
                if (Collection.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    cachedOwnedField = f;
                    break;
                }
            }
            ownedFieldResolved = true;
        }
        if (cachedOwnedField == null) return null;
        try {
            Object obj = cachedOwnedField.get(d);
            if (obj instanceof Collection<?> c) {
                return (Collection<String>) c;
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private void saveDataSafe(Player p, PlayerData d, boolean force) {
        Object dm = plugin.getDataManager();
        if (dm == null || p == null) return;

        long now = System.currentTimeMillis();
        if (!force) {
            Long last = lastSaveMillis.get(p.getUniqueId());
            if (last != null && (now - last) < 5000L) {
                return;
            }
        }
        lastSaveMillis.put(p.getUniqueId(), now);

        if (cachedSaveMode == 0) {
            resolveSaveMethod(dm);
        }

        try {
            switch (cachedSaveMode) {
                case 1 -> cachedSaveMethod.invoke(dm, p);
                case 2 -> { if (d != null) cachedSaveMethod.invoke(dm, d); }
                case 3 -> cachedSaveMethod.invoke(dm, p.getUniqueId());
                case 4 -> { if (d != null) cachedSaveMethod.invoke(dm, p.getUniqueId(), d); }
                case 5 -> { if (d != null) cachedSaveMethod.invoke(dm, p, d); }
                case 6 -> cachedSaveMethod.invoke(dm);
            }
        } catch (Exception ignored) {
        }
    }

    private void resolveSaveMethod(Object dm) {
        for (Method m : dm.getClass().getMethods()) {
            if (!m.getName().toLowerCase().contains("save")) continue;
            int count = m.getParameterCount();
            Class<?>[] pts = m.getParameterTypes();
            if (count == 1) {
                if (pts[0].isAssignableFrom(Player.class)) {
                    cachedSaveMethod = m;
                    cachedSaveMode = 1;
                    return;
                } else if (pts[0].isAssignableFrom(PlayerData.class)) {
                    cachedSaveMethod = m;
                    cachedSaveMode = 2;
                    return;
                } else if (pts[0].isAssignableFrom(UUID.class)) {
                    cachedSaveMethod = m;
                    cachedSaveMode = 3;
                    return;
                }
            } else if (count == 2) {
                if (pts[0].isAssignableFrom(UUID.class) && pts[1].isAssignableFrom(PlayerData.class)) {
                    cachedSaveMethod = m;
                    cachedSaveMode = 4;
                    return;
                } else if (pts[0].isAssignableFrom(Player.class) && pts[1].isAssignableFrom(PlayerData.class)) {
                    cachedSaveMethod = m;
                    cachedSaveMode = 5;
                    return;
                }
            }
        }
        for (Method m : dm.getClass().getMethods()) {
            if (m.getName().toLowerCase().contains("save") && m.getParameterCount() == 0) {
                cachedSaveMethod = m;
                cachedSaveMode = 6;
                return;
            }
        }
        cachedSaveMode = -1;
    }

    private String resolveEquippedId(Player p) {
        if (p == null) return "";
        String cached = activeTitleCache.get(p.getUniqueId());
        if (cached != null) return cached;
        PlayerData d = plugin.getDataManager().getData(p.getUniqueId());
        if (d == null || d.getActiveTitle() == null) {
            activeTitleCache.put(p.getUniqueId(), "");
            return "";
        }
        String fromData = normalizeId(d.getActiveTitle());
        activeTitleCache.put(p.getUniqueId(), fromData);
        return fromData;
    }

    private void refreshVisualName(Player p, String coloredTag) {
        if (p == null) return;
        String target = (coloredTag == null || coloredTag.isEmpty())
                ? p.getName()
                : coloredTag + colorHex(" &f") + p.getName();
        if (!target.equals(p.getDisplayName())) p.setDisplayName(target);
        if (!target.equals(p.getPlayerListName())) p.setPlayerListName(target);
    }
}
