(ns atlas.meta-source-snapshot-test
  "atlas's meta-source pack, its runtime half: watch! keeps the snapshot
   meta-source reads beside a project's files. Moved from atlas's
   app.cart-source-test, without the cart."
  (:require [clojure.test :refer [deftest is testing use-fixtures]]
            [clojure.edn :as edn]
            [clojure.java.io :as io]
            [atlas.registry :as registry]
            [atlas.meta-source :as ms]))

(use-fixtures :each
  (fn [f]
    (registry/reset-all!)
    (require 'atlas.ontology.execution-function :reload)
    (f)
    (registry/reset-all!)))

(defn- eventually [pred]
  (let [deadline (+ (System/currentTimeMillis) 3000)]
    (loop [] (or (pred) (when (< (System/currentTimeMillis) deadline) (Thread/sleep 50) (recur))))))

(deftest watch-keeps-the-snapshot-meta-source-reads
  (registry/register! :fn/get-cart :atlas/execution-function #{:tier/service :domain/cart}
                      {:execution-function/context [:session/id]
                       :execution-function/response [:cart/items]
                       :atlas/impl (fn [ctx] ctx)})
  (let [root (doto (java.io.File/createTempFile "atlas-snapshot" "") .delete .mkdirs)
        path (str (io/file root ".meta-source" "packs" "atlas.edn"))
        read-snap #(edn/read-string (slurp path))]
    (try
      (ms/watch! path)
      (testing "written at once, in meta-source's snapshot format, with the registry as this process has it"
        (is (= :atlas (:pack (read-snap))))
        (is (number? (:written (read-snap))))
        (is (= [:session/id] (get-in (read-snap) [:entities :fn/get-cart :execution-function/context])))
        (is (not-any? :atlas/impl (vals (:entities (read-snap))))))
      (testing "rewritten after a runtime registration"
        (registry/register! :tool/generated :atlas/execution-function #{:tier/service} {:execution-function/context [:x/y]})
        (is (eventually #(= [:x/y] (get-in (read-snap) [:entities :tool/generated :execution-function/context])))))
      (finally (ms/unwatch!)))))
