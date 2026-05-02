(ns app.db
  (:require [datomic.api :as d]))

(defn- uri []
  (let [pg-host (or (System/getenv "POSTGRES_HOST") "localhost")
        pg-port (or (System/getenv "POSTGRES_PORT") "5432")
        pg-db   (or (System/getenv "POSTGRES_DB")   "datomic")
        pg-user (or (System/getenv "POSTGRES_USER") "datomic")
        pg-pass (or (System/getenv "POSTGRES_PASS") "datomic")]
    (str "datomic:sql://users"
         "?jdbc:postgresql://" pg-host ":" pg-port "/" pg-db
         "?user=" pg-user "&password=" pg-pass)))

(defn connect []
  (let [u (uri)]
    (d/create-database u)
    (d/connect u)))
