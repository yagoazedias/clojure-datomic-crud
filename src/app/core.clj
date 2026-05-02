(ns app.core
  (:require [app.db :as db]
            [app.schema :as schema]
            [app.server :as server])
  (:gen-class))

(defn -main [& _]
  (let [port (Integer/parseInt (or (System/getenv "PORT") "3000"))
        conn (db/connect)]
    (schema/install! conn)
    (server/start! conn port)))
