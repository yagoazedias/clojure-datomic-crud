(ns app.users
  (:require [datomic.api :as d])
  (:import [java.util Date UUID]))

(defn create! [conn {:keys [name email]}]
  (let [id (UUID/randomUUID)
        tx @(d/transact conn [{:user/id         id
                               :user/name       name
                               :user/email      email
                               :user/created-at (Date.)}])]
    (d/pull (:db-after tx) '[*] [:user/id id])))

(defn find-all [conn]
  (->> (d/q '[:find (pull ?e [*])
              :where [?e :user/id]]
            (d/db conn))
       (map first)))

(defn find-by-id [conn id]
  (when-let [uuid (try (UUID/fromString id) (catch Exception _ nil))]
    (let [result (d/pull (d/db conn) '[*] [:user/id uuid])]
      (when (:user/id result) result))))

(defn update! [conn id {:keys [name email]}]
  (when-let [uuid (try (UUID/fromString id) (catch Exception _ nil))]
    (let [attrs (cond-> []
                  name  (conj [:db/add [:user/id uuid] :user/name name])
                  email (conj [:db/add [:user/id uuid] :user/email email]))]
      (when (seq attrs)
        @(d/transact conn attrs))
      (let [result (d/pull (d/db conn) '[*] [:user/id uuid])]
        (when (:user/id result) result)))))

(defn delete! [conn id]
  (when-let [uuid (try (UUID/fromString id) (catch Exception _ nil))]
    (when-let [eid (d/q '[:find ?e .
                          :in $ ?id
                          :where [?e :user/id ?id]]
                        (d/db conn) uuid)]
      @(d/transact conn [[:db/retractEntity eid]]))))
